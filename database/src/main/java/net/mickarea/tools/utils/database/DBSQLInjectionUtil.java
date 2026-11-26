/******************************************************************************************************

This file "DBInjectionUtil.java" is part of project "pdc-common-tools" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2024 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.utils.database;

import java.util.Arrays;
import java.util.List;

import net.mickarea.tools.utils.StrUtil;

/**
 * 数据库Sql语句防注入处理工具类
 * @author Michael Pang (Dongcan Pang)
 * @since 2024年5月24日
 */
public final class DBSQLInjectionUtil {
	
	/**
	 * 数据库类型：DB2
	 */
	public static final String DBTYPE_DB2 = "db2";
	/**
	 * 数据库类型：MySQL
	 */
	public static final String DBTYPE_MYSQL = "mysql";
	/**
	 * 数据库类型：MySQL，但是 处理方式与 DBTYPE_MYSQL 不同，它只处理单引号。
	 */
	public static final String DBTYPE_MYSQL_ANSI = "mysql_ansi";
	/**
	 * 数据库类型：Oracle
	 */
	public static final String DBTYPE_ORACLE = "oracle";
	/**
	 * 数据库类型：MS SQL Server
	 */
	public static final String DBTYPE_MS_SQLSERVER = "sqlserver";
	/**
	 * 数据库类型：默认
	 */
	public static final String DBTYPE_DEFAULT = "default";
	
	/**
	 * 这是关于 数据库类型的 一个列表。用于判断 数据库类型 填写是否正确。
	 */
	public static final List<String> DB_TYPE_LIST = 
			Arrays.asList(DBTYPE_DB2, DBTYPE_MYSQL, DBTYPE_MYSQL_ANSI, 
						  DBTYPE_ORACLE, DBTYPE_MS_SQLSERVER, DBTYPE_DEFAULT);

	/**
	 * 定义一个私有构造函数。防止外部把 静态类 实例化。
	 */
	private DBSQLInjectionUtil() {
		// TODO Auto-generated constructor stub
	}
	
	/**
	 * SQL 语句中的条件参数转换，将带特殊符号的SQL语句参数字符串，转换为合规的SQL语句参数字符串
	 * @param dbType 数据库类型字符串(mysql, oracle, sqlserver, db2 等等)
	 * @param sqlParam 待处理的 SQL 语句 条件参数字符串
	 * @return 已处理的SQL语句字符串。如果数据库类型不支持，返回 error: dbType not supported。如果参数为空，则返回空字符串
	 */
	public static String sqlParamEncode(String dbType, String sqlParam) {
		
		// 定义一个返回结果
		String result = "";
		
		// 处理下 type 和 value 
		String type = StrUtil.removeAllBlankStrings(dbType);
		String value = sqlParam==null ? "" : sqlParam;
		
		//先替换空白字符，将其变为一个单空格
		value = value.replaceAll("\\s{2,}", " ");
		
		switch(type) {
		case DBTYPE_MYSQL:
			result = mySqlParamEncode(value);
			break;
		case DBTYPE_DB2:
			result = db2SqlParamEncode(value);
			break;
		default:
			result = defaultSqlParamEncode(value);
			break;
		}
		
		// 返回
		return result;
	}
	
	/**
	 * 默认的防注入处理，只处理单引号
	 * @param sqlParam sql语句参数字符串
	 * @return 替换后的字符串
	 */
	private static String defaultSqlParamEncode(String sqlParam) {
		return sqlParam.replaceAll("\'", "\'\'");
	}
	
	/**
	 * 关于 DB2 数据库的防注入处理
	 * @param sqlParam sql语句参数字符串
	 * @return 替换后的字符串
	 */
	private static String db2SqlParamEncode(String sqlParam) {
		return sqlParam.replaceAll("\'", "\'\'").replaceAll(";", ".");
	}
	
	/**
	 * 关于 MySQL 数据库的防注入处理
	 * @param sqlParam sql语句参数字符串
	 * @return 替换后的字符串
	 */
	private static String mySqlParamEncode(String sqlParam) {
		
		String result = sqlParam;
		
		//如果有反斜杠（因为后面可能替换后有反斜杠，无法判断是拼接的还是原始的。所以要提前判断）
		if(result.indexOf("\\")>=0) {
			result = result.replaceAll("\\\\", "\\\\\\\\");
		}
		//如果有双引号，则替换
		if(result.indexOf("\"")>=0) {
			result = result.replaceAll("\\\"", "\\\\\"");
		}
		//如果有百分号
		if(result.indexOf("%")>=0) {
			result = result.replaceAll("\\%", "\\\\%");
		}
		//如果有单引号
		if(result.indexOf("'")>=0) {
			result = result.replaceAll("\\'", "\\\\'");
		}
		//如果有下划线
		if(result.indexOf("_")>=0) {
			result = result.replaceAll("\\_", "\\\\_");
		}
		//如果有等号
		if(result.indexOf("=")>=0) {
			result = result.replaceAll("\\=", "\\\\=");
		}
		//如果有分号
		if(result.indexOf(";")>=0) {
			result = result.replaceAll("\\;", "\\\\;");
		}
		
		return result;
	}
	
}