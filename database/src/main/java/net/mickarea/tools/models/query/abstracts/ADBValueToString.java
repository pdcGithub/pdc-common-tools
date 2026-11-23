/******************************************************************************************************

This file "AValueToString.java" is part of project "pdc-common-tools" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2024 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.models.query.abstracts;

import net.mickarea.tools.utils.Stdout;
import net.mickarea.tools.utils.database.DBSQLInjectionUtil;

/**
 * 这是一个 关于 Java 对象 转换为 SQL语句字符串信息 的 抽象类。它实现了 IValueToString 接口。
 * <p>因为不同的数据库，对于sql语句中的字符串自动类型转换逻辑有较大差异；所以，建议针对每一个类型的数据库再派生一个单独的类来处理。</p>
 * @author Michael Pang (Dongcan Pang)
 * @since 2024年6月30日
 */
public abstract class ADBValueToString implements IValueToString {

	/**
	 * 目标的数据库类型，参考 DBSQLInjectionUtil 的 DBTYPE 字符串常量
	 */
	private String targetDbType = DBSQLInjectionUtil.DBTYPE_MYSQL;
	
	/**
	 * 获取 目标的数据库类型，参考 DBSQLInjectionUtil 的字符串常量
	 * @return 一个数据类型 的字符串
	 */
	public String getTargetDbType() {
		return this.targetDbType;
	}
	
	/**
	 * 设置  目标的数据库类型，参考 DBSQLInjectionUtil 的字符串常量
	 * @param targetDbType 一个数据类型 的字符串
	 */
	public void setTargetDbType(String targetDbType) {
		// 对于设置的值，要做一个匹配判断，才设置
		if(DBSQLInjectionUtil.DB_TYPE_LIST.contains(targetDbType)) this.targetDbType = targetDbType;
	}

	/**
	 * 构造函数，构建一个 Java 对象 转换为 SQL语句字符串信息 的 抽象类。默认情况下，它的数据库类型 是 DBTYPE_MYSQL
	 */
	public ADBValueToString() {
		// 使用其它 构造函数 统一处理
		this(null);
	}

	/**
	 * 构造函数，构建一个 Java 对象 转换为 SQL语句字符串信息 的 抽象类
	 * @param targetDbType 一个数据类型 的字符串，参考 DBSQLInjectionUtil 的字符串常量
	 */
	public ADBValueToString(String targetDbType) {
		// 用 setter 方法统一设置
		this.setTargetDbType(targetDbType);
	}
	
	/**
	 * 这个函数 将会把 传入的 oriValue 对象，根据所属数据类型 转换为 SQL 语句中的 字符串信息。比如：'AAA' 等等。
	 * <p>这里处理的是字符串结果。如果是 整数、浮点、布尔、时间 等等其它类型，则建议重写该方法</p>
	 * @param oriValue 原始对象
	 * @return 字符串结果。如果 oriValue 为 null，则返回 'null' 。其它，则按照内容拼接 单引号。
	 */
	@Override
	public String valueToString(Object oriValue) {
		// 返回结果
		return Stdout.fplToAnyWhere("'%s'", oriValue==null ? "null" : DBSQLInjectionUtil.sqlParamEncode(this.targetDbType, oriValue.toString()));
	}
	
}
