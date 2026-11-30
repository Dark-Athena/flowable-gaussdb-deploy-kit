-- Verification queries. Run against the Flowable schema.
-- Table names are written UPPERCASE on purpose: on lower_case_table_names=0
-- that is the stored case, on =1 identifier resolution is case-insensitive.

-- 1. Database mode and identifier settings
select current_database(), current_schema();
select datcompatibility from pg_database where datname = current_database();
show lower_case_table_names;

-- 2. Table totals by family
--    expected (6.8.1 auto, lctn=0)        : total 47, ACT 39, FLW 8 (incl. DATABASECHANGELOG/LOCK)
--    expected (6.8.1 pre-created)         : total 45, ACT 39, FLW 6
--    expected (8.0, IDM disabled)         : total 36, ACT 30, FLW 6
--    expected (8.0, IDM enabled)          : total 45, ACT 39, FLW 6
select count(*) as total,
       sum(case when lower(table_name) like 'act%' then 1 else 0 end) as act_tables,
       sum(case when lower(table_name) like 'flw%' then 1 else 0 end) as flw_tables
  from information_schema.tables
 where table_schema = current_schema();

-- 3. Event registry tables (must exist even if you only use BPMN today)
select table_name
  from information_schema.tables
 where table_schema = current_schema()
   and lower(table_name) like 'flw%'
 order by 1;

-- 4. Schema version rows
select name_, value_ from ACT_GE_PROPERTY
 where lower(name_) like '%schema.version%'
 order by 1;

-- 5. Liquibase tracking tables (expected only in the 6.8.1 automatic scenario)
select table_name
  from information_schema.tables
 where table_schema = current_schema()
   and lower(table_name) like '%databasechangelog%'
 order by 1;
