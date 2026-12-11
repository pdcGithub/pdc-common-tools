/**
 * 说明：这里 主要用于创建一些表。它们使用了常规类型的字段，并且将在 java 的 jdbc 处理中进行测试。
 * 作者：庞东灿 ( Pang Dong Can )
 * 创建日期：2026年12月11日
 */

-- 1、数值数据类型 ================================================================================
drop table if exists sqlserver_numeric_data;
create table sqlserver_numeric_data(
data_sid varchar(100) not null primary key,
data_tinyint tinyint,
data_smallint smallint,
data_int int,
data_bigint bigint,
data_decimal decimal(12, 8),
data_numeric numeric(13, 9),
data_float float(30),
data_real real,
data_money money,
data_smallmoney smallmoney,
data_bit bit
);
EXEC sp_addextendedproperty @name = N'MS_Description', @value = '这是用于测试 sqlserver 2016 的 数值 类型信息的一个表', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_numeric_data', @level2type = null, @level2name = null;
EXEC sp_addextendedproperty @name = N'MS_Description', @value = '这是数据的唯一信息', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_numeric_data', @level2type = N'COLUMN', @level2name = 'data_sid';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'tinyint 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_numeric_data', @level2type = N'COLUMN', @level2name = 'data_tinyint';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'smallint 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_numeric_data', @level2type = N'COLUMN', @level2name = 'data_smallint';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'int 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_numeric_data', @level2type = N'COLUMN', @level2name = 'data_int';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'bigint 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_numeric_data', @level2type = N'COLUMN', @level2name = 'data_bigint';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'decimal 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_numeric_data', @level2type = N'COLUMN', @level2name = 'data_decimal';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'numeric 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_numeric_data', @level2type = N'COLUMN', @level2name = 'data_numeric';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'float 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_numeric_data', @level2type = N'COLUMN', @level2name = 'data_float';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'real 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_numeric_data', @level2type = N'COLUMN', @level2name = 'data_real';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'money 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_numeric_data', @level2type = N'COLUMN', @level2name = 'data_money';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'smallmoney 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_numeric_data', @level2type = N'COLUMN', @level2name = 'data_smallmoney';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'bit 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_numeric_data', @level2type = N'COLUMN', @level2name = 'data_bit';

-- 清空测试数据
delete from sqlserver_numeric_data where 1=1;

-- 插入测试数据
insert into sqlserver_numeric_data(
data_sid, data_tinyint, data_smallint, data_int, data_bigint, 
data_decimal, data_numeric, data_float, data_real, data_money, data_smallmoney, data_bit)
values(
'N000001', 255, 32767, 2147483647, 9223372036854775807,
1234.56789012, 1234.567890123, 3.1415926, 2.55, 922337203685477.5807, 214748.3647, 1);
insert into sqlserver_numeric_data(
data_sid, data_tinyint, data_smallint, data_int, data_bigint, 
data_decimal, data_numeric, data_float, data_real, data_money, data_smallmoney, data_bit)
values(
'N000002', 254, 32766, 2147483646, 9223372036854775806,
2234.56789012, 3234.567890123, 4.1415926, 5.55, 922337203685470.5807, 214748.3640, 0);

-- 查询测试数据
select * from sqlserver_numeric_data;

-- 2、日期和时间类型 ==============================================================================
drop table if exists sqlserver_time_data;
create table sqlserver_time_data(
data_sid varchar(100) not null primary key,
data_date date,
data_time time(6),
data_datetime datetime,
data_datetime2 datetime2(6),
data_smalldatetime smalldatetime,
data_datetimeoffset datetimeoffset(6)
);
EXEC sp_addextendedproperty @name = N'MS_Description', @value = '这是用于测试 sqlserver 2016 的 时间 类型信息的一个表', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_time_data', @level2type = null, @level2name = null;
EXEC sp_addextendedproperty @name = N'MS_Description', @value = '这是数据的唯一信息', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_time_data', @level2type = N'COLUMN', @level2name = 'data_sid';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'date 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_time_data', @level2type = N'COLUMN', @level2name = 'data_date';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'time 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_time_data', @level2type = N'COLUMN', @level2name = 'data_time';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'datetime 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_time_data', @level2type = N'COLUMN', @level2name = 'data_datetime';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'datetime2 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_time_data', @level2type = N'COLUMN', @level2name = 'data_datetime2';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'smalldatetime 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_time_data', @level2type = N'COLUMN', @level2name = 'data_smalldatetime';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'datetimeoffset 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_time_data', @level2type = N'COLUMN', @level2name = 'data_datetimeoffset';

-- 清空测试数据
delete from sqlserver_time_data where 1=1;

-- 插入测试数据
insert into sqlserver_time_data(data_sid, data_date, data_time, data_datetime, data_datetime2, data_smalldatetime, data_datetimeoffset)
values('T000001', '2012-12-21', '23:56:10.123456', '2005-2-13 13:22:13.123', '2015-03-13 13:22:13.456123', '1999-7-18 05:12:23', '2008-8-9 13:04:15.123456 +08:00');
insert into sqlserver_time_data(data_sid, data_date, data_time, data_datetime, data_datetime2, data_smalldatetime, data_datetimeoffset)
values('T000002', '2021-12-21', '22:56:10.123456', '2025-2-13 13:22:13.123', '2025-03-13 13:22:13.456123', '1998-7-18 05:12:23', '2018-8-9 13:04:15.123456 +06:00');

-- 查询测试数据
select * from sqlserver_time_data;

-- 3、字符串（字符和字节）类型 ====================================================================
drop table if exists sqlserver_string_data;
create table sqlserver_string_data(
data_sid varchar(100) not null primary key,
data_char char(10),
data_varchar varchar(10),
data_text text,
data_nchar nchar(10),
data_nvarchar nvarchar(10),
data_ntext ntext,
data_binary binary,
data_varbinary varbinary,
data_image image
);
EXEC sp_addextendedproperty @name = N'MS_Description', @value = '这是用于测试 sqlserver 2016 的 字符串 类型信息的一个表', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_string_data', @level2type = null, @level2name = null;
EXEC sp_addextendedproperty @name = N'MS_Description', @value = '这是数据的唯一信息', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_string_data', @level2type = N'COLUMN', @level2name = 'data_sid';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'char 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_string_data', @level2type = N'COLUMN', @level2name = 'data_char';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'varchar 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_string_data', @level2type = N'COLUMN', @level2name = 'data_varchar';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'text 类型 测试（已弃用）以varchar(max)代替', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_string_data', @level2type = N'COLUMN', @level2name = 'data_text';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'nchar 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_string_data', @level2type = N'COLUMN', @level2name = 'data_nchar';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'nvarchar 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_string_data', @level2type = N'COLUMN', @level2name = 'data_nvarchar';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'ntext 类型 测试（已弃用）以nvarchar(max)代替', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_string_data', @level2type = N'COLUMN', @level2name = 'data_ntext';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'binary 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_string_data', @level2type = N'COLUMN', @level2name = 'data_binary';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'varbinary 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_string_data', @level2type = N'COLUMN', @level2name = 'data_varbinary';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'image 类型 测试（已弃用）以varbinary(max)代替', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_string_data', @level2type = N'COLUMN', @level2name = 'data_image';

-- 清空测试数据
delete from sqlserver_string_data where 1=1;

-- 插入测试数据
insert into sqlserver_string_data(data_sid, data_char, data_varchar, data_text, data_nchar, data_nvarchar, data_ntext, data_binary, data_varbinary, data_image)
values('S000001', 'AB', 'CD', 'abcdef', '测试', '好的测试', '这是一个测试数据', 0x01, 0x02, 0x03);
insert into sqlserver_string_data(data_sid, data_char, data_varchar, data_text, data_nchar, data_nvarchar, data_ntext, data_binary, data_varbinary, data_image)
values('S000002', 'EF', 'GH', 'ijklmn', '明白', '明白吗', '测试数据好吗', 0xFF, 0xEE, 0xDD);

-- 查询测试数据
select * from sqlserver_string_data;

-- 4、空间数据类型 ================================================================================
drop table if exists sqlserver_space_data;
create table sqlserver_space_data(
data_sid varchar(100) not null primary key,
data_geography geography,
data_geometry geometry
);
EXEC sp_addextendedproperty @name = N'MS_Description', @value = '这是用于测试 sqlserver 2016 的 空间 类型信息的一个表', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_space_data', @level2type = null, @level2name = null;
EXEC sp_addextendedproperty @name = N'MS_Description', @value = '这是数据的唯一信息', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_space_data', @level2type = N'COLUMN', @level2name = 'data_sid';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'geography 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_space_data', @level2type = N'COLUMN', @level2name = 'data_geography';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'geometry 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_space_data', @level2type = N'COLUMN', @level2name = 'data_geometry';

-- 清空测试数据
delete from sqlserver_space_data where 1=1;

-- 插入测试数据
insert into sqlserver_space_data(data_sid, data_geography, data_geometry) 
values('P000001', geography::STGeomFromText('LINESTRING(-122.360 47.656, -122.343 47.656 )', 4326), geometry::STGeomFromText('LINESTRING(1 1, 5 1, 3 5, 1 1)', 0));
insert into sqlserver_space_data(data_sid, data_geography, data_geometry) 
values('P000002', geography::STGeomFromText('LINESTRING(-122.360 47.656, -122.343 47.656 )', 4326), geometry::STGeomFromText('LINESTRING(1 1, 5 1, 3 5, 1 1)', 0));

-- 查询测试数据
select * from sqlserver_space_data;

-- 5、其它特殊数据数值类型 ========================================================================
drop table if exists sqlserver_others_data;
create table sqlserver_others_data(
data_sid varchar(100) not null primary key,
data_xml xml,
data_uniqueidentifier uniqueidentifier,
data_rowversion rowversion,
data_sql_variant sql_variant,
data_hierarchyid hierarchyid
);
EXEC sp_addextendedproperty @name = N'MS_Description', @value = '这是用于测试 sqlserver 2016 的 其它特殊 类型信息的一个表', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_others_data', @level2type = null, @level2name = null;
EXEC sp_addextendedproperty @name = N'MS_Description', @value = '这是数据的唯一信息', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_others_data', @level2type = N'COLUMN', @level2name = 'data_sid';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'xml 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_others_data', @level2type = N'COLUMN', @level2name = 'data_xml';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'uniqueidentifier 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_others_data', @level2type = N'COLUMN', @level2name = 'data_uniqueidentifier';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'rowversion 类型 测试（自动维护）', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_others_data', @level2type = N'COLUMN', @level2name = 'data_rowversion';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'sql_variant 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_others_data', @level2type = N'COLUMN', @level2name = 'data_sql_variant';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'hierarchyid 类型 测试', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_others_data', @level2type = N'COLUMN', @level2name = 'data_hierarchyid';

drop table if exists sqlserver_others_data2;
create table sqlserver_others_data2(
data_sid varchar(100) not null primary key,
data_timestamp timestamp /* 因为表 'sqlserver_others_data' 已经有了一个时间戳列，所以无法添加列 'data_timestamp'。 */
);
EXEC sp_addextendedproperty @name = N'MS_Description', @value = '这是用于测试 sqlserver 2016 的 其它特殊 类型信息的一个表', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_others_data2', @level2type = null, @level2name = null;
EXEC sp_addextendedproperty @name = N'MS_Description', @value = '这是数据的唯一信息', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_others_data2', @level2type = N'COLUMN', @level2name = 'data_sid';
EXEC sp_addextendedproperty @name = N'MS_Description', @value = 'timestamp 类型 测试（自动维护）', @level0type = N'SCHEMA', @level0name = 'dbo', @level1type = N'TABLE', @level1name = 'sqlserver_others_data2', @level2type = N'COLUMN', @level2name = 'data_timestamp';

-- 清空测试数据
delete from sqlserver_others_data where 1=1;
delete from sqlserver_others_data2 where 1=1;

-- 插入测试数据
insert into sqlserver_others_data(data_sid, data_xml, data_uniqueidentifier, data_sql_variant, data_hierarchyid)
values('O0000001', '<Person><ID>1</ID><Name>刘备</Name></Person>', NEWID(), '这是字符', HierarchyID::Parse('/1/2/3/'));
insert into sqlserver_others_data(data_sid, data_xml, data_uniqueidentifier, data_sql_variant, data_hierarchyid)
values('O0000002', '<Person><ID>2</ID><Name>关羽</Name></Person>', NEWID(), 123, HierarchyID::Parse('/1/2/'));

insert into sqlserver_others_data2(data_sid) values('O0000003');
insert into sqlserver_others_data2(data_sid) values('O0000004');

-- 查询测试数据
select * from sqlserver_others_data;
select * from sqlserver_others_data2;
