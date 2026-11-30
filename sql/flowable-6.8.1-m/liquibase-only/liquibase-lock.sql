-- Only needed for the automatic-schema recipe on lower_case_table_names=0
-- (Flowable 6.8.1 + event registry + Liquibase + GaussMLiquibaseDatabase).
-- On M mode LOCKED must be back-quoted; double quotes are string literals.
CREATE TABLE FLW_EV_DATABASECHANGELOGLOCK (
  ID INT NOT NULL,
  `LOCKED` BIT(1) NOT NULL,
  LOCKGRANTED datetime NULL,
  LOCKEDBY VARCHAR(255) NULL,
  CONSTRAINT PK_FLW_EV_DATABASECHANGELOGLOCK PRIMARY KEY (ID)
);
