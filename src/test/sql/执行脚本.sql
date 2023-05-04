--规则1执行初始化sql
create table TABLE1
(
    ID   NUMBER(10) PRIMARY KEY,
    NAME VARCHAR2(10) ,
    AGE  VARCHAR2(10)
);

--规则6执行初始化sql
CREATE TABLE table6 (id integer NOT NULL PRIMARY KEY,name char(8));
CREATE TRIGGER table6_trigger before update on table6 referencing old as o new as n for each row when ( n.name = '2' ) set n.name = '3';

--规则7执行初始化sql
CREATE TABLE table7 (
    id integer NOT NULL PRIMARY KEY,
    name char(8)
);

--规则8执行初始化sql
CREATE TABLE table8_1 (
    id integer NOT NULL PRIMARY KEY,
    name char(8)
);
CREATE TABLE table8 (
    bookid integer NOT NULL PRIMARY KEY,
    bookName char(20) NOT NULL,
    categoryId integer NOT NULL REFERENCES table8_1(id)
);
--规则9执行初始化sql
CREATE TABLE table9 (
                        id integer NOT NULL PRIMARY KEY,
                        name char(8)
);
INSERT INTO table9 (id,name) values (1,'小明');
select name from (select name from table9);

--规则10执行初始化sql
CREATE TABLE table10 (
    id integer NOT NULL PRIMARY KEY,
    name char(8),
    hobby char(8)
);
select id,name,hobby from table10;


--规则25执行初始化sql
CREATE TABLE table25 (
    id integer NOT NULL PRIMARY KEY,
    name char(8)
);
CREATE TABLE table25_1 (
    id integer NOT NULL PRIMARY KEY,
    name char(8)
);
select name from table25 union select name from table25_1;

--规则26执行初始化sql
CREATE TABLE table26 (
  id integer NOT NULL PRIMARY KEY,
  name char(8)
);
SELECT id,name FROM table26 WHERE id != 1;

--规则27执行初始化sql
CREATE TABLE table27 (
    id integer NOT NULL PRIMARY KEY,
    name char(8)
);
ALTER TABLE table27 DROP COLUMN name;

--规则28执行初始化sql
CREATE TABLE table28 (
    id integer NOT NULL PRIMARY KEY,
    name char(8)
);
ALTER TABLE table28 DROP PRIMARY KEY;

--规则29执行初始化sql
CREATE TABLE table29 (
    id integer NOT NULL PRIMARY KEY,
    name char(8),
    value char(8)
);
SELECT name FROM table29 WHERE name LIKE '%abc' AND id LIKE '' AND value = 2;

--规则30执行初始化sql
CREATE TABLE table30 (id integer);

--规则31执行初始化sql
CREATE TABLE table31 (
    id integer NOT NULL PRIMARY KEY,
    name char(8)
);
select * from table31 for update;

--规则32执行初始化sql
CREATE TABLE table32 (
    id integer NOT NULL PRIMARY KEY,
    name char(8),
    age integer
);
CREATE TABLE table32_1 (
    id integer NOT NULL PRIMARY KEY,
    name char(8),
    age integer
);
SELECT * FROM table32 WHERE age = (SELECT MAX(age) FROM table32_1);

--规则33执行初始化sql
CREATE TABLE table33 (
    book_id integer NOT NULL PRIMARY KEY,
    name char(8),
    age integer
);
SELECT a.id FROM table33 a;

--规则34执行初始化sql
CREATE TABLE table34 (
    id integer NOT NULL PRIMARY KEY,
    name char(8),
    age integer
);
SELECT id FROM table34;

--规则35执行初始化sql
CREATE TABLE table35 (
    id integer NOT NULL PRIMARY KEY,
    name char(8),
    age integer
);
CREATE TABLE table35_1 (
    book_id integer NOT NULL PRIMARY KEY,
    name char(8),
    id integer
);
SELECT * FROM table35 WHERE id IN (SELECT id FROM table35_1);