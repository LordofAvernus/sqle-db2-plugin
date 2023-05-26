--规则1执行初始化sql
create table table1(ID  INTEGER  primary key NOT NULL);
create table table1_1(ID INTEGER  primary key NOT NULL,NAME VARCHAR(250));
--规则2
create table table2(ID  INTEGER primary key NOT NULL,age INTEGER);
INSERT INTO TABLE2
(ID,AGE)
VALUES(1,10);
--规则3
create table table3(ID  INTEGER primary key NOT NULL);
create table table3_1(ID INTEGER primary key NOT NULL,NAME VARCHAR(250));
INSERT INTO DB2INST1.TABLE3
(ID)
VALUES(1);
INSERT INTO DB2INST1.TABLE3_1
(ID,NAME)
VALUES(1,'测试');
--规则4
create table table4(ID  INTEGER primary key NOT NULL,NAME VARCHAR(250), AGE INTEGER);
CREATE  VIEW table4_1 AS select id from table4;
CREATE  INDEX NAME ON TABLE4(NAME);
CREATE  INDEX AGE ON TABLE4(AGE);
--规则5
create table table5(ID  INTEGER primary key NOT NULL,NAME VARCHAR(250));
INSERT INTO DB2INST1.TABLE5
(ID, NAME)
VALUES(1, 'Brazil');
--规则6执行初始化sql
CREATE TABLE table6 (id integer NOT NULL PRIMARY KEY,name varchar(8));
CREATE TRIGGER table6_trigger before update on table6 referencing old as o new as n for each row when ( n.name = '2' ) set n.name = '3';

--规则7执行初始化sql
CREATE TABLE table7 (
                        id integer NOT NULL PRIMARY KEY,
                        name varchar(8)
);

--规则8执行初始化sql
CREATE TABLE table8_1 (
                          id integer NOT NULL PRIMARY KEY,
                          name varchar(8)
);
CREATE TABLE table8 (
                        bookid integer NOT NULL PRIMARY KEY,
                        bookName varchar(20) NOT NULL,
                        categoryId integer NOT NULL REFERENCES table8_1(id)
);
--规则9执行初始化sql
CREATE TABLE table9 (
                        id integer NOT NULL PRIMARY KEY,
                        name varchar(18)
);
INSERT INTO table9 (id,name) values (1,'小明');

--规则10执行初始化sql
CREATE TABLE table10 (
                         id integer NOT NULL PRIMARY KEY,
                         name varchar(8),
                         hobby varchar(8)
);

--规则13
CREATE TABLE table13 (ID INT primary key NOT NULL);
CREATE TABLE table13_1 (ID INT primary key NOT NULL);
--规则14
CREATE TABLE table14 (ID INT primary key NOT NULL,NAME VARCHAR(50));
--规则16
create table table16 ( id  integer primary key NOT NULL,  name  varchar(10), age  varchar(10) ,gender varchar(10),
                       class   varchar(10) ,teacher varchar(10));
create table table16_1 ( id  integer primary key NOT NULL,  name  varchar(10), age  varchar(10) ,gender varchar(10),
                         class   varchar(10) ,teacher varchar(10));
--规则17
create table table17(ID  INTEGER primary key NOT NULL,NAME VARCHAR(250));
--规则18
create table table18_1(ID  INTEGER primary key NOT NULL,NAME VARCHAR(250));
--规则19
create table table19(ID  INTEGER primary key NOT NULL,col1 VARCHAR(250));
create table table19_1(ID  INTEGER primary key NOT NULL,col2 VARCHAR(250));
create table table19_2(ID  INTEGER primary key NOT NULL,col3 VARCHAR(250));
create table table19_3(ID  INTEGER primary key NOT NULL,col4 VARCHAR(250));
INSERT INTO DB2INST1.TABLE19
(ID)
VALUES(1);
INSERT INTO DB2INST1.TABLE19_1
(ID)
VALUES(1);
INSERT INTO DB2INST1.TABLE19_2
(ID)
VALUES(1);
INSERT INTO DB2INST1.TABLE19_3
(ID)
VALUES(1);
--规则20
create table table20(ID  INTEGER primary key NOT NULL,age integer,name VARCHAR(250));
--规则21
create table table21(ID  INTEGER primary key NOT NULL,column1 integer,column2 integer);
create table table21_1(ID  INTEGER primary key NOT NULL,column1 integer,column2 integer);
INSERT INTO DB2INST1.TABLE21_1
(ID, COLUMN1, COLUMN2)
VALUES(10, 10, 10);
--规则22
create table table22(ID  INTEGER primary key NOT NULL,AGE integer,NAME VARCHAR(250));
INSERT INTO DB2INST1.TABLE22
(ID, AGE, NAME)
VALUES(1, 2, 'test');
INSERT INTO DB2INST1.TABLE22
(ID, AGE, NAME)
VALUES(2, 1, 'aaa');
--规则23
create table table23(ID  INTEGER primary key NOT NULL,col1 integer,age integer);
create table table23_1(ID  INTEGER primary key NOT NULL,age integer);
create table table23_2(ID  INTEGER primary key NOT NULL,age integer);
create table table23_3(ID  INTEGER primary key NOT NULL,age integer);
create table table23_4(ID  INTEGER primary key NOT NULL,age integer);
INSERT INTO DB2INST1.TABLE23
(ID, COL1, AGE)
VALUES(1, 1, 0);
INSERT INTO DB2INST1.TABLE23_1
(ID, AGE)
VALUES(1, 1);
INSERT INTO DB2INST1.TABLE23_2
(ID, AGE)
VALUES(1, 2);
INSERT INTO DB2INST1.TABLE23_3
(ID, AGE)
VALUES(1, 3);
INSERT INTO DB2INST1.TABLE23_4
(ID, AGE)
VALUES(1, 4);

--规则24执行初始化sql
CREATE TABLE table24 (
                         id integer NOT NULL PRIMARY KEY,
                         name varchar(8)
);
CREATE TABLE table24_1 (
                           id integer NOT NULL PRIMARY KEY,
                           name varchar(8)
);
CREATE TABLE table24_2 (
                           id integer NOT NULL PRIMARY KEY,
                           name varchar(8)
);

--规则25执行初始化sql
CREATE TABLE table25 (
                         id integer NOT NULL PRIMARY KEY,
                         name varchar(8)
);
CREATE TABLE table25_1 (
                           id integer NOT NULL PRIMARY KEY,
                           name varchar(8)
);

--规则26执行初始化sql
CREATE TABLE table26 (
                         id integer NOT NULL PRIMARY KEY,
                         name varchar(8)
);

--规则27执行初始化sql
CREATE TABLE table27 (
                         id integer NOT NULL PRIMARY KEY,
                         name varchar(8)
);

--规则28执行初始化sql
CREATE TABLE table28 (
                         id integer NOT NULL PRIMARY KEY,
                         name varchar(8)
);

--规则29执行初始化sql
CREATE TABLE table29 (
                         id integer NOT NULL PRIMARY KEY,
                         name varchar(8),
                         value varchar(8)
);

--规则30执行初始化sql
CREATE TABLE table30 (id integer);

--规则31执行初始化sql
CREATE TABLE table31 (
                         id integer NOT NULL PRIMARY KEY,
                         name varchar(8)
);

--规则32执行初始化sql
CREATE TABLE table32 (
                         id integer NOT NULL PRIMARY KEY,
                         name varchar(8),
                         age integer
);
CREATE TABLE table32_1 (
                           id integer NOT NULL PRIMARY KEY,
                           name varchar(8),
                           age integer
);

--规则33执行初始化sql
CREATE TABLE table33 (
                         book_id integer NOT NULL PRIMARY KEY,
                         name varchar(8),
                         age integer
);

--规则34执行初始化sql
CREATE TABLE table34 (
                         id integer NOT NULL PRIMARY KEY,
                         name varchar(18),
                         age integer
);
insert into table34 (id,name,age) values (1,'小花',18);
insert into table34 (id,name,age) values (2,'小名',18);
insert into table34 (id,name,age) values (3,'小明',18);
insert into table34 (id,name,age) values (4,'小陆',18);
insert into table34 (id,name,age) values (5,'2',18);
insert into table34 (id,name,age) values (6,'2',19);
insert into table34 (id,name,age) values (7,'2',20);

--规则35执行初始化sql
CREATE TABLE table35 (
                         id integer NOT NULL PRIMARY KEY,
                         name varchar(18),
                         age integer
);
CREATE TABLE table35_1 (
                           book_id integer NOT NULL PRIMARY KEY,
                           name varchar(18),
                           id integer
);
--规则36执行初始化sql
create table table36(ID  INTEGER primary key NOT NULL,NAME VARCHAR(250));
CREATE INDEX table36_index_name ON table36 (id);
--规则37执行初始化sql
create table table37(ID  INTEGER primary key NOT NULL,NAME VARCHAR(250));
CREATE INDEX table37_index_name ON table37 (id);
--规则38执行初始化sql
create table table38(ID  INTEGER primary key NOT NULL,NAME VARCHAR(250));
CREATE  INDEX table38Index ON table38 (id,name);
--规则39执行初始化sql
create table table39(ID  INTEGER primary key NOT NULL,NAME VARCHAR(250));
--规则40执行初始化sql
create table table40(ID  INTEGER primary key NOT NULL,NAME VARCHAR(250));

--规则41执行初始化sql
CREATE TABLE TABLE41(
                        id integer NOT null,
                        name varchar(250) NOT null,
                        age varchar(250)
);
CREATE TABLESPACE TABLE41_TABLESPACE;

--规则43执行初始化sql
create table table43(ID  INTEGER primary key NOT NULL,NAME VARCHAR(250));
create table table43_1(ID INTEGER primary key NOT NULL,table43_id INTEGER,NAME VARCHAR(250));
create table table43_2(ID INTEGER primary key NOT NULL,table43_1_id INTEGER,NAME VARCHAR(250));
create table table43_3(ID INTEGER primary key NOT NULL,table43_2_id INTEGER,NAME VARCHAR(250));
create table table43_4(ID INTEGER primary key NOT NULL,table43_3_id INTEGER,NAME VARCHAR(250));
create table table43_5(ID INTEGER primary key NOT NULL,table43_4_id INTEGER,NAME VARCHAR(250));
--规则45执行初始化sql
create table table45(ID  INTEGER primary key NOT NULL,NAME VARCHAR(250));
CREATE  INDEX table45_index ON table45 (id,name);
--规则47执行初始化sql
create table table47(ID  INTEGER primary key NOT NULL,NAME VARCHAR(250));
--规则48执行初始化sql
create table table48(ID  INTEGER primary key NOT NULL,NAME VARCHAR(250));
--规则49执行初始化sql
CREATE TABLE TABLE49( id bigint,name varchar(25));

--规则50执行初始化sql
CREATE TABLE TABLE50( id bigint,name varchar(25));

--规则47执行初始化sql
CREATE TABLE table47_1 (id integer  primary KEY NOT null,name varchar(250) ,age integer ,proname CLOB );

--规则48执行初始化sql
CREATE TABLE table48 (id integer  primary KEY NOT null,name varchar(250) ,age integer ,proname varchar(250) );

--规则51执行初始化sql
CREATE TABLE table51 (
                         id integer ,
                         name varchar(18),
                         age integer
);
--规则52执行初始化sql
CREATE TABLE table52 (
                         id integer ,
                         name varchar(18),
                         age integer
);
CREATE TABLE table52_1 (
                           id varchar(18) ,
                           name varchar(18),
                           age integer
);
CREATE TABLE table52_2 (
                           id integer ,
                           name varchar(18),
                           age integer
);


--规则53执行初始化sql
CREATE TABLE table53 (
                         id integer ,
                         name varchar(18) NOT null,
                         age integer
);

--规则54执行初始化sql
CREATE TABLE table54 (
                         id integer ,
                         name varchar(18) NOT null,
                         age integer,
                         value varchar(18)
);
--规则55执行初始化sql
CREATE TABLE table55 (
                         id integer ,
                         name varchar(18) NOT null,
                         age integer
);
--规则56执行初始化sql
CREATE TABLE table56 (
                         id integer NOT NULL unique,
                         name varchar(18) NOT NULL
);
CREATE TABLE table56_1 (
                           id integer ,
                           name varchar(18) NOT NULL,
                           CONSTRAINT table56_1_fk foreign key(id) references table56 (id)
);
--规则57执行初始化sql
CREATE TABLE TABLE57 (
                         id bigint,
                         name varchar(20)
);
--规则58执行初始化sql
CREATE TABLE TABLE58(
                        id bigint NOT NULL UNIQUE,
                        name varchar(25)
);

--规则59执行初始化sql
CREATE TABLE TABLE59 (
                         id bigint,
                         name varchar(20)
);
--规则60执行初始化sql
CREATE TABLE TABLE60(id bigint,name varchar(25));
CREATE view table60_view as select * from table60;

