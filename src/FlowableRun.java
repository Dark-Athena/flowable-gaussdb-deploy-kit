import org.flowable.engine.*;
import org.flowable.common.engine.impl.AbstractEngineConfiguration;
import org.flowable.common.engine.impl.history.HistoryLevel;
import org.flowable.engine.impl.cfg.StandaloneProcessEngineConfiguration;

import java.util.Properties;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.flowable.engine.history.HistoricProcessInstance;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FlowableRun {
    static final String BPMN = """
<?xml version="1.0" encoding="UTF-8"?>
<definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL"
             xmlns:flowable="http://flowable.org/bpmn"
             targetNamespace="http://lab/flowable">
  <process id="leave" name="Leave approval" isExecutable="true">
    <startEvent id="start"/>
    <sequenceFlow id="f1" sourceRef="start" targetRef="approve"/>
    <userTask id="approve" name="Approve leave" flowable:assignee="${assignee}"/>
    <sequenceFlow id="f2" sourceRef="approve" targetRef="end"/>
    <endEvent id="end"/>
  </process>
</definitions>
""";

    static final String BPMN_ASYNC = """
<?xml version="1.0" encoding="UTF-8"?>
<definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL"
             xmlns:flowable="http://flowable.org/bpmn"
             targetNamespace="http://lab/flowable">
  <process id="leaveAsync" name="Leave async" isExecutable="true">
    <startEvent id="start"/>
    <sequenceFlow id="f1" sourceRef="start" targetRef="approve"/>
    <userTask id="approve" name="Approve leave" flowable:assignee="kermit"/>
    <sequenceFlow id="f2" sourceRef="approve" targetRef="svc"/>
    <serviceTask id="svc" name="async echo" flowable:async="true" flowable:expression="${days}"/>
    <sequenceFlow id="f3" sourceRef="svc" targetRef="end"/>
    <endEvent id="end"/>
  </process>
</definitions>
""";

    public static void main(String[] a) throws Exception {
        String driver = a[0], url = a[1], user = a[2], pass = a[3];
        boolean async = a.length > 4 && a[4].equalsIgnoreCase("async");

        long t0 = System.currentTimeMillis();
        StandaloneProcessEngineConfiguration cfg = new GaussProcessEngineConfiguration();
        cfg.setJdbcDriver(driver);
        cfg.setJdbcUrl(url);
        cfg.setJdbcUsername(user);
        cfg.setJdbcPassword(pass);
        cfg.setDatabaseSchemaUpdate(System.getProperty("lab.schemaUpdate", ProcessEngineConfiguration.DB_SCHEMA_UPDATE_TRUE));
        cfg.setHistoryLevel(HistoryLevel.FULL);
        cfg.setAsyncExecutorActivate(async);
        cfg.setDisableIdmEngine(true);
        if (System.getProperty("lab.mapdrivers") != null) {
            Properties map = AbstractEngineConfiguration.getDefaultDatabaseTypeMappings();
            map.setProperty("openGauss", "postgres");
            map.setProperty("GaussDB", "postgres");
            ((GaussProcessEngineConfiguration) cfg).withTypeMappings(map);
        }
        if (System.getProperty("lab.dbtype") != null) {
            cfg.setDatabaseType(System.getProperty("lab.dbtype"));
        }

        ProcessEngine engine = cfg.buildProcessEngine();
        long t1 = System.currentTimeMillis();
        System.out.println("ENGINE       = " + ProcessEngine.VERSION);
        System.out.println("DBTYPE       = " + engine.getProcessEngineConfiguration().getDatabaseType());
        System.out.println("DDL_MS       = " + (t1 - t0));
        System.out.println("SCHEMA_VER   = " + engine.getManagementService().getProperties().get("schema.version"));

        RepositoryService repo = engine.getRepositoryService();
        RuntimeService rt = engine.getRuntimeService();
        TaskService ts = engine.getTaskService();
        HistoryService hs = engine.getHistoryService();

        Deployment dep = repo.createDeployment().name("probe").addString("leave.bpmn20.xml", BPMN).deploy();
        System.out.println("DEPLOY_ID    = " + dep.getId());
        repo.createDeployment().name("probe-tA").tenantId("tA").addString("leave-tA.bpmn20.xml", BPMN).deploy();

        Map<String, Object> vars = new HashMap<>();
        vars.put("assignee", "kermit");
        vars.put("days", 3);
        vars.put("bigText", "x".repeat(4000));
        vars.put("binData", new byte[300 * 1024]);
        ProcessInstance pi = rt.startProcessInstanceByKey("leave", "biz-001", vars);
        System.out.println("PI_STARTED   = " + pi.getId() + " ended=" + pi.isEnded());

        List<Task> tasks = ts.createTaskQuery().processInstanceId(pi.getId()).list();
        System.out.println("TASKS        = " + tasks.size() + (tasks.isEmpty() ? "" : " / " + tasks.get(0).getName() + " / " + tasks.get(0).getAssignee()));

        Task task = tasks.get(0);
        ts.complete(task.getId(), Map.of("approved", true));
        System.out.println("TASK_DONE");

        HistoricProcessInstance h = hs.createHistoricProcessInstanceQuery().processInstanceId(pi.getId()).singleResult();
        System.out.println("HISTORY      = ended=" + (h.getEndTime() != null) + " durationMs=" + h.getDurationInMillis());
        System.out.println("HIST_TASKS   = " + hs.createHistoricTaskInstanceQuery().processInstanceId(pi.getId()).finished().count());
        System.out.println("VAR_BIGTEXT  = " + ((String) hs.createHistoricVariableInstanceQuery().processInstanceId(pi.getId()).variableName("bigText").singleResult().getValue()).length());
        byte[] bin = (byte[]) hs.createHistoricVariableInstanceQuery().processInstanceId(pi.getId()).variableName("binData").singleResult().getValue();
        System.out.println("VAR_BIN      = " + bin.length);

        long pdWithout = repo.createProcessDefinitionQuery().processDefinitionKey("leave").processDefinitionWithoutTenantId().count();
        long depWithout = repo.createDeploymentQuery().deploymentWithoutTenantId().count();
        ProcessInstance piTenant = rt.startProcessInstanceByKeyAndTenantId("leave", "biz-tA", vars, "tA");
        long tTenant = ts.createTaskQuery().taskTenantId("tA").count();
        long tWithout = ts.createTaskQuery().taskWithoutTenantId().count();
        System.out.println("TENANT_Q     = pdWithoutTenant=" + pdWithout + " depWithoutTenant=" + depWithout
                + " taskTenant(tA)=" + tTenant + " taskWithoutTenant=" + tWithout);
        try (java.sql.Connection c = engine.getProcessEngineConfiguration().getDataSource().getConnection();
             java.sql.Statement s = c.createStatement()) {
            try (java.sql.ResultSet r = s.executeQuery(
                    "select count(*), sum(case when TENANT_ID_ is null then 1 else 0 end) from ACT_RE_DEPLOYMENT")) {
                r.next();
                System.out.println("RAW_DEPLOY   = rows=" + r.getInt(1) + " tenant_is_null=" + r.getInt(2));
            }
            try (java.sql.ResultSet r = s.executeQuery(
                    "select TENANT_ID_, count(*) from ACT_RU_EXECUTION group by TENANT_ID_")) {
                while (r.next()) {
                    System.out.println("RAW_EXEC     = tenant=" + (r.getString(1) == null ? "<NULL>" : "'" + r.getString(1) + "'") + " n=" + r.getInt(2));
                }
            }
        }
        for (Task t : ts.createTaskQuery().processInstanceId(piTenant.getId()).list()) {
            ts.complete(t.getId());
        }

        if (async) {
            repo.createDeployment().name("probe-async").addString("leave-async.bpmn20.xml", BPMN_ASYNC).deploy();
            ProcessInstance pia = rt.startProcessInstanceByKey("leaveAsync", Map.of("days", 5));
            Task ta = ts.createTaskQuery().processInstanceId(pia.getId()).singleResult();
            ts.complete(ta.getId());
            long deadline = System.currentTimeMillis() + 30000;
            long waiting = 1, dead = 0;
            HistoricProcessInstance ha = null;
            while (System.currentTimeMillis() < deadline) {
                waiting = engine.getManagementService().createJobQuery().count();
                dead = engine.getManagementService().createDeadLetterJobQuery().count();
                ha = hs.createHistoricProcessInstanceQuery().processInstanceId(pia.getId()).singleResult();
                if (waiting == 0 && (ha == null || ha.getEndTime() != null)) break;
                Thread.sleep(500);
            }
            System.out.println("ASYNC_JOBS   = waiting=" + waiting + " dead=" + dead
                    + " ended=" + (ha != null && ha.getEndTime() != null));
        }

        engine.close();
        System.out.println("RESULT       = SUCCESS");
    }
}
