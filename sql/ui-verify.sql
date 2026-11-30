-- Verification for the Flowable UI 6.8.1 + GaussDB M deployment.
-- Expected numbers below are from the tested baseline (Kernel 507, driver 506).

-- 1. Database mode
select current_database(), current_schema();
select datcompatibility from pg_database where datname = current_database();

-- 2. First UI start creates 87 tables in total:
--    45 process/IDM tables + 42 tables of the other engines and the UI apps.
select count(*) as total
  from information_schema.tables
 where table_schema = current_schema();

-- 3. Liquibase bookkeeping rows per prefix (observed: 1/2/3/8/5/2/15/2)
select 'ACT_ADM' as prefix, count(*) as rows from ACT_ADM_DATABASECHANGELOG
union all select 'ACT_DE', count(*) from ACT_DE_DATABASECHANGELOG
union all select 'FLW_EV', count(*) from FLW_EV_DATABASECHANGELOG
union all select 'ACT_DMN', count(*) from ACT_DMN_DATABASECHANGELOG
union all select 'ACT_FO', count(*) from ACT_FO_DATABASECHANGELOG
union all select 'ACT_CO', count(*) from ACT_CO_DATABASECHANGELOG
union all select 'ACT_CMMN', count(*) from ACT_CMMN_DATABASECHANGELOG
union all select 'ACT_APP', count(*) from ACT_APP_DATABASECHANGELOG
order by 1;

-- 4. Default admin user (password 'test' after first UI start)
select id_, first_, last_, email_ from ACT_ID_USER;

-- 5. Engine schema versions
select name_, value_ from ACT_GE_PROPERTY
 where lower(name_) like '%schema.version%'
 order by 1;

-- 6. UI smoke test: deploy + run a one-user-task process, complete the task,
--    then these queries show the closed instance and its history.
select proc_def_id_, start_time_, end_time_
  from ACT_HI_PROCINST
 order by start_time_ desc;

select name_, assignee_, start_time_, end_time_
  from ACT_HI_TASKINST
 order by start_time_ desc;

-- 7. Modeler smoke test: model created in the UI editor
select id, name, model_key, version, created_by from ACT_DE_MODEL;