/**
 * 说明：这里 主要用于创建一些表。它们使用了常规类型的字段，并且将在 java 的 jdbc 处理中进行测试。
 * 作者：庞东灿 ( Pang Dong Can )
 * 创建日期：2026年12月10日
 */

-- 1、数值数据类型 ================================================================================
drop table oracle_numeric_data;
create table oracle_numeric_data(
data_sid varchar2(100) not null primary key,
data_number number(20, 6),
data_float float,
data_binary_float binary_float,
data_binary_double binary_double,
data_integer integer,
data_int int,
data_smallint smallint,
data_decimal decimal(10, 5),
data_real real,
data_numeric numeric(10, 3)
);
comment on table oracle_numeric_data is '这是用于测试 oracle 11 的 数值 类型信息的一个表';
comment on column oracle_numeric_data.data_sid is '这是数据的唯一信息';
comment on column oracle_numeric_data.data_number is 'number 类型 测试';
comment on column oracle_numeric_data.data_float is 'float 类型 测试。NUMBER 的子类型，精度用二进制位数表示（1-126）';
comment on column oracle_numeric_data.data_binary_float is 'binary_float 类型 测试';
comment on column oracle_numeric_data.data_binary_double is 'binary_double 类型 测试';
comment on column oracle_numeric_data.data_integer is 'integer 类型 测试。NUMBER 的别名';
comment on column oracle_numeric_data.data_int is 'int 类型 测试。NUMBER 的别名';
comment on column oracle_numeric_data.data_smallint is 'smallint 类型 测试。NUMBER 的别名';
comment on column oracle_numeric_data.data_decimal is 'decimal 类型 测试。NUMBER 的别名';
comment on column oracle_numeric_data.data_real is 'real 类型 测试。转换为 float(63)';
comment on column oracle_numeric_data.data_numeric is 'numeric 类型 测试。NUMBER 的别名';

-- 清空测试数据
delete from oracle_numeric_data where 1=1;

-- 插入测试数据
insert into oracle_numeric_data(
data_sid, data_number, data_float, data_binary_float, data_binary_double, data_integer,
data_int, data_smallint, data_decimal, data_real, data_numeric)
values(
'N0000001', 1234567890.123456, 3.1415, 2.1234, 5.123456789, 123456789012,
4567895887, 256, 27896.12345, 5.1234, 789.123);
insert into oracle_numeric_data(
data_sid, data_number, data_float, data_binary_float, data_binary_double, data_integer,
data_int, data_smallint, data_decimal, data_real, data_numeric)
values(
'N0000002', 2234567890.123456, 4.1415, 3.1234, 6.123456789, 223456789012,
5567895887, 356, 37896.12345, 6.1234, 889.123);
-- 提交
commit;

-- 查询测试数据
select * from oracle_numeric_data;

-- 2、日期和时间类型 ==============================================================================
drop table oracle_time_data;
create table oracle_time_data(
data_sid varchar2(100) not null primary key,
data_date date,
data_timestamp timestamp,
data_timestamp_with_t_zone timestamp with time zone,
data_timestamp_witth_lt_zone timestamp with local time zone,
data_interval_year_to_month interval year to month,
data_interval_day_to_second interval day to second
);
comment on table oracle_time_data is '这是用于测试 oracle 11 的 时间 类型信息的一个表';
comment on column oracle_time_data.data_sid is '这是数据的唯一信息';
comment on column oracle_time_data.data_date is 'date 类型 测试';
comment on column oracle_time_data.data_timestamp is 'timestamp 类型 测试';
comment on column oracle_time_data.data_timestamp_with_t_zone is 'timestamp with time zone 类型 测试';
comment on column oracle_time_data.data_timestamp_witth_lt_zone is 'timestamp with local time zone 类型 测试';
comment on column oracle_time_data.data_interval_year_to_month is 'interval year to month 类型 测试';
comment on column oracle_time_data.data_interval_day_to_second is 'interval day to second 类型 测试';

-- 清空测试数据
delete from oracle_time_data where 1=1;

-- 插入测试数据
insert into oracle_time_data(data_sid, data_date, data_timestamp, data_timestamp_with_t_zone, data_timestamp_witth_lt_zone, 
data_interval_year_to_month, data_interval_day_to_second)
values('T000001', date '2012-12-21', timestamp '2020-01-22 13:20:56.000', timestamp '1999-10-15 20:12:30.123 +08:00', timestamp '1977-02-23 13:20:56.000', 
interval '12-1' year to month, interval '3 12:30:15.5' day to second);
insert into oracle_time_data(data_sid, data_date, data_timestamp, data_timestamp_with_t_zone, data_timestamp_witth_lt_zone, 
data_interval_year_to_month, data_interval_day_to_second)
values('T000002', date '2022-1-22', timestamp '2025-11-13 13:20:56.000', timestamp '2000-10-15 20:12:30.123 +08:00', timestamp '2017-02-23 13:20:56.000', 
interval '10-2' year to month, interval '6 12:30:15.5' day to second);
-- 提交
commit;

-- 查询测试数据
select * from oracle_time_data;

-- 3、字符串（字符和字节）类型 ======================================================================
drop table oracle_string_data;
create table oracle_string_data(
data_sid varchar2(100) not null primary key,
data_char char(5),
data_varchar varchar(5),
data_varchar2 varchar2(5),
data_nchar nchar(10),
data_nvarchar2 nvarchar2(10),
data_clob clob,
data_nclob nclob,
data_long long,
/* data_long_raw long raw, */
data_blob blob,
data_bfile bfile,
data_raw raw(10)
);
comment on table oracle_string_data is '这是用于测试 oracle 11 的 字符串 类型信息的一个表';
comment on column oracle_string_data.data_sid is '这是数据的唯一信息';
comment on column oracle_string_data.data_char is 'char 类型 测试';
comment on column oracle_string_data.data_varchar is 'varchar 类型 测试';
comment on column oracle_string_data.data_varchar2 is 'varchar2 类型 测试';
comment on column oracle_string_data.data_nchar is 'nchar 类型 测试。存储 Unicode 字符';
comment on column oracle_string_data.data_nvarchar2 is 'nvarchar2 类型 测试。存储 Unicode 字符';
comment on column oracle_string_data.data_clob is 'clob 类型 测试';
comment on column oracle_string_data.data_nclob is 'nclob 类型 测试。Unicode的大文本';
comment on column oracle_string_data.data_long is 'long 类型 测试。（遗留类型） 变长字符数据。用 clob 代替';
/* comment on column oracle_string_data.data_long_raw is 'long raw 类型 测试。（遗留类型） 变长二进制数据。用 blob 代替'; */
comment on column oracle_string_data.data_blob is 'blob 类型 测试';
comment on column oracle_string_data.data_bfile is 'bfile 类型 测试';
comment on column oracle_string_data.data_raw is 'raw 类型 测试。变长二进制数据，类似 VARCHAR2 但 Oracle 不会做字符集转换。';

-- 因为一个表不能有2个 long 类型字段，所以再建一个，用来测试 long raw 类型
drop table oracle_string_data2;
create table oracle_string_data2(
data_sid varchar2(100) not null primary key,
data_long_raw long raw
);
comment on table oracle_string_data2 is '这是用于测试 oracle 11 的 字符串 类型信息的一个表（这里用于测试 long raw 类型）';
comment on column oracle_string_data2.data_sid is '这是数据的唯一信息';
comment on column oracle_string_data2.data_long_raw is 'long raw 类型 测试。（遗留类型） 变长二进制数据。用 blob 代替';

-- 清空测试数据
delete from oracle_string_data where 1=1;
delete from oracle_string_data2 where 1=1;

-- 对于 bfile 它需要一个文件夹 和 文件名。（这里需要一个创建文件夹的权限，可以用DBA 或者 其它有权限的用户处理）
-- create or replace directory mydir as 'C:\\webapps\\imgshow';

-- 查询 文件夹创建是否完成。如果完成这里会显示一个文件夹信息。
select * from dba_directories;

-- 插入测试数据
insert into oracle_string_data(
data_sid, data_char, data_varchar, data_varchar2, data_nchar, data_nvarchar2, 
data_clob, data_nclob, data_long, /*data_long_raw,*/ data_blob, data_bfile, data_raw)
values(
'S000001', 'AB', 'CD', 'EF', '测试', '测试2',
'abcdefghijklmn', '这是一个测试字符串。', 'This is long data.', hextoraw('5555'), bfilename('mydir', 'test.jpg'), hextoraw('6666'));
insert into oracle_string_data(
data_sid, data_char, data_varchar, data_varchar2, data_nchar, data_nvarchar2, 
data_clob, data_nclob, data_long, /*data_long_raw,*/ data_blob, data_bfile, data_raw)
values(
'S000002', 'FF', 'EE', 'DD', '好的', '好的2',
'idkdjfdidididd', '好吧，这是一个字符串。', 'This is long data. 2', hextoraw('3333'), bfilename('mydir', 'test2.jpg'), hextoraw('4444'));

insert into oracle_string_data2(data_sid, data_long_raw) values ('S000003', hextoraw('1111'));
insert into oracle_string_data2(data_sid, data_long_raw) values ('S000004', hextoraw('2222'));

-- 提交
commit;

-- 查询测试数据
select * from oracle_string_data;
select * from oracle_string_data2;

-- 4、空间数据类型 ================================================================================
drop table oracle_space_data;
create table oracle_space_data(
data_sid varchar2(100) not null primary key,
data_sdo_geometry sdo_geometry
);
comment on table oracle_space_data is '这是用于测试 oracle 11 的 空间 类型信息的一个表';
comment on column oracle_space_data.data_sid is '这是数据的唯一信息';
comment on column oracle_space_data.data_sdo_geometry is 'sdo_geometry 类型 测试';

-- 清空测试数据
delete from oracle_space_data where 1=1;

-- 插入测试数据
insert into oracle_space_data(data_sid, data_sdo_geometry)
values(
'P0000001', 
SDO_GEOMETRY(2003, -- 2D polygon
             4326, -- WGS84
             NULL, 
             SDO_ELEM_INFO_ARRAY(1,1003,3), -- rectangle
             SDO_ORDINATE_ARRAY(1,1, 5,7) -- lower-left, upper-right
             )
);
insert into oracle_space_data(data_sid, data_sdo_geometry) 
values(
'P0000002', 
SDO_GEOMETRY(2003, -- 2D polygon
             4326, -- WGS84
             NULL, 
             SDO_ELEM_INFO_ARRAY(1,1003,3), -- rectangle
             SDO_ORDINATE_ARRAY(1,1, 5,7) -- lower-left, upper-right
             )
);
-- 提交
commit;

-- 查询测试数据
select * from oracle_space_data;

-- 5、其它特殊数据数值类型 ==========================================================================
drop table oracle_others_data;
create table oracle_others_data(
data_sid varchar2(100) not null primary key,
data_rowid rowid,
data_urowid urowid,
data_sys_anydata sys.anydata,
/* sys.anytype 不能用来建表 */
data_sys_anydataset sys.anydataset,
data_xml sys.xmltype,
data_uri sys.uritype
);
comment on table oracle_others_data is '这是用于测试 oracle 11 的 其它特殊 类型信息的一个表';
comment on column oracle_others_data.data_sid is '这是数据的唯一信息';
comment on column oracle_others_data.data_rowid is 'rowid 类型 测试';
comment on column oracle_others_data.data_urowid is 'urowid 类型 测试';
comment on column oracle_others_data.data_sys_anydata is 'sys.anydata 类型 测试';
comment on column oracle_others_data.data_sys_anydataset is 'sys.anydataset 类型 测试';
comment on column oracle_others_data.data_xml is 'sys.xmltype 类型 测试';
comment on column oracle_others_data.data_uri is 'sys.uritype 类型 测试';

-- 清空测试数据
delete from oracle_others_data where 1=1;

-- 插入测试数据
insert into oracle_others_data(
data_sid, 
data_rowid, 
data_urowid, 
data_sys_anydata, 
data_sys_anydataset, 
data_xml, 
data_uri) 
values(
'O0000001', 
(select min(rowid) from oracle_numeric_data), 
(select max(rowid) from oracle_numeric_data), 
sys.anydata.ConvertNumber(100), 
null, 
sys.xmltype('<person><name>张四</name><age>12</age></person>'),
SYS.URIFactory.getURI('http://www.oracle.com'));
insert into oracle_others_data(
data_sid, 
data_rowid, 
data_urowid, 
data_sys_anydata, 
data_sys_anydataset, 
data_xml, 
data_uri) 
values(
'O0000002', 
(select min(rowid) from oracle_time_data), 
(select max(rowid) from oracle_time_data), 
sys.anydata.ConvertVarchar2('测试文本222'), 
null, 
sys.xmltype('<person><name>章邯2</name><age>52</age></person>'),
SYS.URIFactory.getURI('http://www.baidu.com'));
-- 提交
commit;

-- 对于 anydataset，无法直接一条sql构建，需要一个过程处理。
DECLARE
  v_type  SYS.ANYTYPE;
  v_set   SYS.ANYDATASET;
BEGIN
  -- 1. 开始构造：声明这个集合装的是 VARCHAR2 类型
  SYS.ANYDATASET.BeginCreate(DBMS_TYPES.TYPECODE_VARCHAR2, v_type, v_set);
  -- 2. 添加第一个值
  v_set.AddInstance;
  v_set.SetVarchar2('string1');
  -- 3. 添加第二个值
  v_set.AddInstance;
  v_set.SetVarchar2('string2');
  -- 4. 结束构造
  SYS.ANYDATASET.EndCreate(v_set);
  -- 5. 更新到表中（这里直接更新2个记录）
  update oracle_others_data set data_sys_anydataset = v_set;
  COMMIT;
END;

-- 查询测试数据
select * from oracle_others_data;
