import org.flowable.engine.*;
import org.flowable.engine.impl.cfg.StandaloneProcessEngineConfiguration;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.eventregistry.impl.EventRegistryEngine;
import org.flowable.eventregistry.impl.cfg.StandaloneEventRegistryEngineConfiguration;
import org.flowable.task.api.Task;

import java.sql.*;
import java.util.Map;

public class Probe681 {
    static final String BPMN = """
<?xml version="1.0" encoding="UTF-8"?>
<definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL"
             xmlns:flowable="http://flowable.org/bpmn"
             targetNamespace="http://lab/flowable">
  <process id="leave" name="Leave" isExecutable="true">
    <startEvent id="start"/>
    <sequenceFlow id="f1" sourceRef="start" targetRef="approve"/>
    <userTask id="approve" name="Approve" flowable:assignee="kermit"/>
    <sequenceFlow id="f2" sourceRef="approve" targetRef="end"/>
    <endEvent id="end"/>
  </process>
</definitions>
""";

    public static void main(String[] a) throws Exception {
        String mode = a[0], driver = a[1], url = a[2], user = a[3], pass = a[4];
        long t0 = System.currentTimeMillis();
        if (mode.equals("event")) {
            StandaloneEventRegistryEngineConfiguration cfg = new StandaloneEventRegistryEngineConfiguration();
            cfg.setJdbcDriver(driver);
            cfg.setJdbcUrl(url);
            cfg.setJdbcUsername(user);
            cfg.setJdbcPassword(pass);
            cfg.setDatabaseSchemaUpdate(System.getProperty("lab.schemaUpdate", "true"));
            if (System.getProperty("lab.dbtype") != null) cfg.setDatabaseType(System.getProperty("lab.dbtype"));
            if (System.getProperty("lab.schema") != null) cfg.setDatabaseSchema(System.getProperty("lab.schema"));
            EventRegistryEngine engine = cfg.buildEventRegistryEngine();
            System.out.println("ENGINE       = event-registry (flowable 6.8.1)");
            System.out.println("DBTYPE       = " + engine.getEventRegistryEngineConfiguration().getDatabaseType());
            engine.close();
        } else {
            StandaloneProcessEngineConfiguration cfg = new StandaloneProcessEngineConfiguration();
            cfg.setJdbcDriver(driver);
            cfg.setJdbcUrl(url);
            cfg.setJdbcUsername(user);
            cfg.setJdbcPassword(pass);
            cfg.setDatabaseSchemaUpdate(System.getProperty("lab.schemaUpdate", "true"));
            if (Boolean.getBoolean("lab.disableIdm")) cfg.setDisableIdmEngine(true);
            if (Boolean.getBoolean("lab.disableEventRegistry")) cfg.setDisableEventRegistry(true);
            if (System.getProperty("lab.dbtype") != null) cfg.setDatabaseType(System.getProperty("lab.dbtype"));
            if (System.getProperty("lab.schema") != null) cfg.setDatabaseSchema(System.getProperty("lab.schema"));
            ProcessEngine engine = cfg.buildProcessEngine();
            System.out.println("ENGINE       = process (flowable 6.8.1)");
            System.out.println("DBTYPE       = " + engine.getProcessEngineConfiguration().getDatabaseType());
            engine.getRepositoryService().createDeployment().name("p").addString("leave.bpmn20.xml", BPMN).deploy();
            ProcessInstance pi = engine.getRuntimeService().startProcessInstanceByKey("leave", Map.of("x", 1));
            Task t = engine.getTaskService().createTaskQuery().processInstanceId(pi.getId()).singleResult();
            System.out.println("TASK         = " + t.getName() + " / " + t.getAssignee());
            engine.getTaskService().complete(t.getId());
            System.out.println("RESULT       = SUCCESS");
            engine.close();
        }
        System.out.println("ELAPSED_MS   = " + (System.currentTimeMillis() - t0));

        try (Connection c = DriverManager.getConnection(url, user, pass); Statement s = c.createStatement()) {
            try (ResultSet r = s.executeQuery("select count(*) from information_schema.tables where table_schema = current_schema() and lower(table_name) like 'event%'")) {
                r.next();
                System.out.println("EVENT_TABLES = " + r.getInt(1));
            }
            try (ResultSet r = s.executeQuery("select count(*) from information_schema.tables where lower(table_name) like 'databasechangelog%'")) {
                r.next();
                System.out.println("LB_TABLES    = " + r.getInt(1));
            }
            try (ResultSet r = s.executeQuery("select current_schema()")) {
                r.next();
                System.out.println("CUR_SCHEMA   = " + r.getString(1));
            }
        }
    }
}