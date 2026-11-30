-- Flowable 6.8.1 event registry tables (MySQL dialect, GaussDB M compatible).
-- Converted from org/flowable/eventregistry/db/liquibase/flowable-eventregistry-db-changelog.xml (changeSet 1 + 2).
-- Used only for the pre-created-schema recipe; bypasses Liquibase entirely.

create table FLW_EVENT_DEPLOYMENT (
    ID_ varchar(255) not null,
    NAME_ varchar(255),
    CATEGORY_ varchar(255),
    DEPLOY_TIME_ datetime(3),
    TENANT_ID_ varchar(255),
    PARENT_DEPLOYMENT_ID_ varchar(255),
    primary key (ID_)
);

create table FLW_EVENT_RESOURCE (
    ID_ varchar(255) not null,
    NAME_ varchar(255),
    DEPLOYMENT_ID_ varchar(255),
    RESOURCE_BYTES_ longblob,
    primary key (ID_)
);

create table FLW_EVENT_DEFINITION (
    ID_ varchar(255) not null,
    NAME_ varchar(255),
    VERSION_ int,
    KEY_ varchar(255),
    CATEGORY_ varchar(255),
    DEPLOYMENT_ID_ varchar(255),
    TENANT_ID_ varchar(255),
    RESOURCE_NAME_ varchar(255),
    DESCRIPTION_ varchar(255),
    primary key (ID_)
);

create unique index ACT_IDX_EVENT_DEF_UNIQ on FLW_EVENT_DEFINITION (KEY_, VERSION_, TENANT_ID_);

create table FLW_CHANNEL_DEFINITION (
    ID_ varchar(255) not null,
    NAME_ varchar(255),
    VERSION_ int,
    KEY_ varchar(255),
    CATEGORY_ varchar(255),
    DEPLOYMENT_ID_ varchar(255),
    CREATE_TIME_ datetime(3),
    TENANT_ID_ varchar(255),
    RESOURCE_NAME_ varchar(255),
    DESCRIPTION_ varchar(255),
    TYPE_ varchar(255),
    IMPLEMENTATION_ varchar(255),
    primary key (ID_)
);

create unique index ACT_IDX_CHANNEL_DEF_UNIQ on FLW_CHANNEL_DEFINITION (KEY_, VERSION_, TENANT_ID_);
