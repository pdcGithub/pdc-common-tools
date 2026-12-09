/**
 * 说明：这里 主要用于创建一些表。它们使用了常规类型的字段，并且将在 java 的 jdbc 处理中进行测试。
 * 作者：庞东灿 ( Pang Dong Can )
 * 创建日期：2026年12月09日
 */

-- 1、数值类型 ================================================================================
drop table if exists mysql_numeric_data;
create table mysql_numeric_data(
data_sid varchar(100) not null primary key comment '这是数据的唯一信息',
data_bit bit comment 'bit 类型 测试',
data_tinyint tinyint comment 'tinyint 类型测试',
data_boolean boolean comment 'boolean 类型测试。相当于 tinyint(1)',
data_smallint smallint comment 'smallint 类型测试',
data_mediumint mediumint comment 'mediumint 类型测试',
data_int int comment 'int 类型测试',
data_integer integer comment 'integer 类型测试。它是 int 的同义词',
data_bigint bigint comment 'bigint 类型测试',
data_decimal decimal(12, 3) comment 'decimal 类型测试',
data_dec dec(12, 3) comment 'dec 类型测试。它是 decimal 的同义词',
data_numeric numeric(12, 3) comment 'numeric 类型测试。它是 decimal 的同义词',
data_fixed fixed(12, 3) comment 'fixed 类型测试。它是 decimal 的同义词',
data_float float comment 'float 类型测试',
data_double double comment 'double 类型测试',
data_double_precision double precision comment 'double precision 类型测试。它是 double 的同义词',
data_real real comment 'real 类型测试。它是 double 的同义词。如果 REAL_AS_FLOAT 模式开启，则为 float 的同义词'
) comment '这是用于测试 mysql 8 的 数值 类型信息的一个表';

-- 清空测试数据
delete from mysql_numeric_data where 1=1;

-- 插入测试数据
insert into mysql_numeric_data(data_sid, 
data_bit, data_tinyint, data_boolean, data_smallint, data_mediumint, data_int, data_integer, data_bigint,
data_decimal, data_dec, data_numeric, data_fixed, data_float, data_double, data_double_precision, data_real)
values('N0000000001',
0x1, 127, TRUE, 32767, 8388607, 2147483647, 2147483646, 9223372036854775807,
123456789.111, 123456789.222, 123456789.333, 123456789.444, 3.1417, 9.123456789012, 9.555456789012, 9.666456789012);
insert into mysql_numeric_data(data_sid, 
data_bit, data_tinyint, data_boolean, data_smallint, data_mediumint, data_int, data_integer, data_bigint,
data_decimal, data_dec, data_numeric, data_fixed, data_float, data_double, data_double_precision, data_real)
values('N0000000002',
0x0, 126, FALSE, 32765, 8388602, 2147483643, 2147483642, 9223372036854775802,
523456789.111, 523456789.222, 523456789.333, 523456789.444, 3.1416, 9.123456789222, 9.555456789333, 9.666456789555);

-- 查询测试数据
select * from mysql_numeric_data;

-- 2、日期和时间类型 ================================================================================
drop table if exists mysql_time_data;
create table mysql_time_data(
data_sid varchar(100) not null primary key comment '这是数据的唯一信息',
data_date date comment '这是 date 类型 测试。',
data_datetime datetime(6) comment '这是 datetime 类型 测试',
data_timestamp timestamp(6) comment '这是 timestamp 类型测试',
data_time time(6) comment '这是 time 类型测试',
data_year year comment '这是 year 类型测试'
) comment '这是用于测试 mysql 8 的 时间 类型信息的一个表';

-- 清空测试数据
delete from mysql_time_data where 1=1;

-- 插入测试数据
insert into mysql_time_data(data_sid, data_date, data_datetime, data_timestamp, data_time, data_year)
values('T0000000001', '2012-12-21', '2000-12-23 22:10:30.123456', '2026-1-15 22:10:30.123456', '23:59:55.123456', '1998');
insert into mysql_time_data(data_sid, data_date, data_datetime, data_timestamp, data_time, data_year)
values('T0000000002', '2012-10-11', '2000-10-22 22:10:30.123456', '2026-2-10 22:10:30.123456', '20:55:03.123456', '1995');

-- 查询测试数据
select * from mysql_time_data;

-- 3、字符串（字符和字节）类型 ================================================================================
drop table if exists mysql_string_data;
create table mysql_string_data(
data_sid varchar(100) not null primary key comment '这是数据的唯一信息',
data_char char(5) comment 'char 类型 测试',
data_varchar varchar(5) comment 'varchar 类型 测试',
data_binary binary(2) comment 'binary 类型 测试',
data_varbinary varbinary(5) comment 'varbinary 类型 测试',
data_tinyblog tinyblob comment 'tinyblob 类型 测试',
data_tinytext tinytext comment 'tinytext 类型 测试',
data_blog blob comment 'blob 类型 测试',
data_text text comment 'text 类型 测试',
data_mediumblob mediumblob comment 'mediumblob 类型 测试',
data_mediumtext mediumtext comment 'mediumtext 类型 测试',
data_longblob longblob comment 'longblob 类型 测试',
data_longtext longtext comment 'longtext 类型 测试',
data_enum ENUM('A','B','C') comment 'enum 类型 测试',
data_set SET('HELLO', 'HI', 'THK') comment 'set 类型 测试'
) comment '这是用于测试 mysql 8 的 字符、字节 类型信息的一个表';

-- 清空测试数据
delete from mysql_string_data where 1=1;

-- 插入测试数据
insert into mysql_string_data(
data_sid, 
data_char, data_varchar, data_binary, data_varbinary, data_tinyblog, data_tinytext, data_blog, data_text, 
data_mediumblob, data_mediumtext, data_longblob, data_longtext, data_enum, data_set)
values(
'S0000000001',
'A', 'A1', 0x1, 0x2, 0xFFFF, 'I am tinytext.', 0xAAAA, 'I am text.',
0xBBBB, 'I am mediumtext.', 0xCCCC, 'I am longtext.', 'A', 'HELLO,HI');
insert into mysql_string_data(
data_sid, 
data_char, data_varchar, data_binary, data_varbinary, data_tinyblog, data_tinytext, data_blog, data_text, 
data_mediumblob, data_mediumtext, data_longblob, data_longtext, data_enum, data_set)
values(
'S0000000002',
'C', 'C1', 0x3, 0x4, 0xEEEE, 'I am tinytext 2.', 0x3333, 'I am text 2.',
0x4444, 'I am mediumtext 2.', 0x5555, 'I am longtext 2.', 'B', 'HELLO,HI,THK');

-- 查询测试数据
select * from mysql_string_data;

-- 4、空间数据类型 ================================================================================
drop table if exists mysql_space_data;
create table mysql_space_data(
data_sid varchar(100) not null primary key comment '这是数据的唯一信息',
data_geometry geometry comment 'geometry 类型 测试',
data_point point comment 'point 类型 测试',
data_linestring linestring comment 'linestring 类型 测试',
data_polygon polygon comment 'polygon 类型 测试',
data_multipoint multipoint comment 'multipoint 类型 测试',
data_multilinestring multilinestring comment 'multilinestring 类型 测试',
data_multipolygon multipolygon comment 'multipolygon 类型 测试',
data_geometrycollection geometrycollection comment 'geometrycollection 类型 测试'
) comment '这是用于测试 mysql 8 的 空间 类型信息的一个表';

-- 清空测试数据
delete from mysql_space_data where 1=1;

-- 插入测试数据
insert into mysql_space_data(
data_sid,
data_geometry, data_point, data_linestring, data_polygon,
data_multipoint, data_multilinestring, data_multipolygon, data_geometrycollection)
values(
'P0000000001', 
ST_GeomFromText('POINT(0 0)'), 
ST_GeomFromText('POINT(1 1)'), 
ST_GeomFromText('LINESTRING(0 0, 1 1, 2 2)'), 
ST_GeomFromText('POLYGON((0 0, 10 0, 10 10, 0 10, 0 0))'),
ST_GeomFromText('MULTIPOINT((1 1), (2 2), (3 3))'), 
ST_GeomFromText('MULTILINESTRING((1 1,2 2,3 3),(4 4,5 5))'), 
ST_GeomFromText('MULTIPOLYGON(((103 35,104 35,104 36,103 36,103 35)),((103 36,104 36,104 37,103 36)))'),
ST_GeomFromText('GEOMETRYCOLLECTION(POINT(103 35), LINESTRING(103 35, 103 37))')
);
insert into mysql_space_data(
data_sid,
data_geometry, data_point, data_linestring, data_polygon,
data_multipoint, data_multilinestring, data_multipolygon, data_geometrycollection)
values(
'P0000000002', 
ST_GeomFromText('POINT(0 1)'), 
ST_GeomFromText('POINT(2 2)'), 
ST_GeomFromText('LINESTRING(1 1, 2 2, 3 3)'), 
ST_GeomFromText('POLYGON((1 1, 11 1, 11 11, 1 11, 1 1))'),
ST_GeomFromText('MULTIPOINT((1 1), (2 2), (3 3))'), 
ST_GeomFromText('MULTILINESTRING((1 1,2 2,3 3),(4 4,5 5))'), 
ST_GeomFromText('MULTIPOLYGON(((103 35,104 35,104 36,103 36,103 35)),((103 36,104 36,104 37,103 36)))'),
ST_GeomFromText('GEOMETRYCOLLECTION(POINT(103 35), LINESTRING(103 35, 103 37))')
);

-- 查询测试数据
select * from mysql_space_data;

-- 5、其它类型（JSON） ================================================================================
drop table if exists mysql_others_data;
create table mysql_others_data(
data_sid varchar(100) not null primary key comment '这是数据的唯一信息',
data_json json comment 'json 类型 测试'
) comment '这是用于测试 mysql 8 的 其它 类型信息的一个表';

-- 清空测试数据
delete from mysql_others_data where 1=1;

-- 插入测试数据
insert into mysql_others_data(data_sid, data_json) values('O0000000001', '{"name":"Tom", "tags":["vip","beta"], "age":30}');
insert into mysql_others_data(data_sid, data_json) values('O0000000002', '{"name":"Jack", "tags":["admin"], "age":44}');

-- 查询测试数据
select * from mysql_others_data;
