/******************************************************************************************************

This file "DBValidUtil.java" is part of project "pdc-common-tools" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2023 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.utils.database;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import net.mickarea.tools.annotation.MyIdGroup;
import net.mickarea.tools.annotation.MyTableOrView;
import net.mickarea.tools.annotation.MyVirtualEntity;
import net.mickarea.tools.models.SimpleDBData;
import net.mickarea.tools.utils.AnnotationUtil;
import net.mickarea.tools.utils.ListUtil;
import net.mickarea.tools.utils.Stdout;
import net.mickarea.tools.utils.StrUtil;

/**
 * 数据库操作中的参数校验类
 * @author Michael Pang (Dongcan Pang)
 * @version 1.0
 * @since 2023年7月14日-2023年10月21日
 */
public final class DBValidUtil {

	/**
	 * 一个DDL的关键字数组 create、alter、drop、truncate、comment、grant、revoke
	 */
	private final static String[] ddlKeyWords = new String[]{"create", "alter", "drop", "truncate", "comment", "grant", "revoke"};
	
	/**
	 * 一个DML的关键字数组 select、update、delete、insert、merge
	 */
	private final static String[] dmlKeyWords = new String[]{"select", "update", "delete", "insert", "merge"};
	
	/**
	 * 构造函数，私有
	 */
	private DBValidUtil() {
		// TODO Auto-generated constructor stub
	}
	
	/**
	 * 校验 将要执行的Sql语句 是否符合执行要求
	 * @param preSql 将要执行的Sql语句，参数的位置以 '?' 符号代替。<p>比如 <code>select * from test_a where id=? </code></p>
	 * @param params 对应替换符的sql语句参数值列表。参数值与替换符必须一一对应
	 * @param sqlType sql语句类型，参考：DBStaticUtil 类中的 SQL_TYPE_INSERT、SQL_TYPE_SELECT、SQL_TYPE_DELETE、SQL_TYPE_UPDATE
	 * @return 如果校验不通过会返回内容；如果校验通过返回空字符串。
	 */
	public static String validateParams(String preSql, List<?> params, String sqlType) {
		
		// 先定义一个返回结果（校验通过则空字符，不通过则返回提示的消息）
		String sb = "";
		
		// 首先，preSql 不能为空。
		if(StrUtil.isEmptyString(preSql)) {
			sb = "Parameter validation failed, 'preSql' is empty.";
			return sb;
		}
		
		// 对于 sqlType 有类型要求
		if(!DBStaticUtil.SQL_TYPE_LIST.contains(sqlType)) {
			sb = "Parameter validation failed, 'sqlType' is not within the specified range.";
			return sb;
		}
		
		// 计算语句中 有多少个预处理符号。最少要有一个
		int preCount = StrUtil.countString(preSql, "[\\?]");
		if(preCount<=0) {
			sb = "Parameter validation failed, the statement does not contain the preprocessed parameter '?'.";
			return sb;
		}
		
		// 然后，校验 preSql 的内容。不能有 DML 以及 其它非本次用的 DDL
		if(!validateSQL(preSql, sqlType)) {
			sb = "Parameter validation failed, "
					+ "'preSql' contains illegal SQL operations "
					+ "(DDL operations such as drop, alter, etc. cannot be used; "
					+ "other DML statements cannot be used in this method)";
			return sb;
		}
		
		// 然后，参数列表为不能为空
		if(ListUtil.isEmptyList(params)){
			sb = "Parameter validation failed, the parameter list is empty";
			return sb;
		}
		
		// 最后校验 preSql 的预处理符号 和 参数数量 是否匹配。
		if(DBStaticUtil.SQL_TYPE_INSERT.equalsIgnoreCase(sqlType)) {
			// 至于 insert 语句进行二维校验
			
			// 首先，检查 List 传入的参数，是否全都是 List 。因为 insert 需要的是 二维 List
			long notListCount = params.stream().filter(o->!(o instanceof List)).count();
			if(notListCount>0) {
				sb = "Parameter validation failed, the parameters of the insert statement are incorrect, "
						+ "the insert statement requires two-dimensional parameters. "
						+ "For example, a type like List<List<Object>>";
				return sb;
			}
			
			// 如果都是list，则排查是否有长度与预处理不匹配的。
			@SuppressWarnings("rawtypes")
			long notMatchCount = params.stream().filter(o->((List)o).size()!=preCount).count();
			if(notMatchCount>0) {
				sb = "Parameter validation failed, the number of parameters does not match the number of placeholders '?'";
				return sb;
			}
			
		} else if(preCount!=params.size()) {
			//其他做一维校验
			sb = "Parameter validation failed, the number of parameters does not match the number of placeholders '?'";
			return sb;
		}
		
		return sb;
	}
	
	/**
	 * 校验 实体对象是否合规。虚拟实体类必须有 MyVirtualEntity注解 或者 MyTableOrView注解
	 * @param virtualEntityClass 虚拟的实体对象类
	 * @return 如果校验不通过会返回内容；如果校验通过返回空字符串。
	 */
	public static String validateParams(Class<?> virtualEntityClass) {
		
		// 定义一个返回结果
		String sb = "";
		
		// 如果为 null 则返回异常消息。
		if(virtualEntityClass==null) {
			sb = "Parameter validation failed, the entity object class cannot be null.";
			return sb;
		}
		
		// 如果 类 没有 对应注解，则返回异常消息
		if(!AnnotationUtil.isAnnotationPresentByOne(virtualEntityClass, Arrays.asList(MyTableOrView.class, MyVirtualEntity.class))) {
			sb = "Parameter validation failed, "
					+ "the entity object class must have the annotation @MyVirtualEntity or @MyTableOrView.";
			return sb;
		}
		
		// 返回结果
		return sb;
		
	}
	
	/**
	 * 校验 存储过程或者函数的名称 是否正确填写。
	 * @param funcOrProcName 数据库存储过程 或者 函数名称
	 * @param type 类型：proc 、 func ，参考：DBStaticUtil 中 OBJ_TYPE_FUNC 和 OBJ_TYPE_PROC
	 * @return 如果校验不通过，返回错误信息；否则，返回空
	 */
	public static String validateParams(String funcOrProcName, String type) {
		
		// 定义一个返回结果
		String sb = "";
		
		// 首先，判断 类型是否填写正确
		List<String> typeList = Arrays.asList(DBStaticUtil.OBJ_TYPE_FUNC, DBStaticUtil.OBJ_TYPE_PROC);
		if(!typeList.contains(type)) {
			sb = "Parameter validation failed, 'type' is not within the specified range.";
			return sb;
		}
		
		// 然后，判断 funcOrProcName 是否为空
		if(StrUtil.isEmptyString(funcOrProcName)) {
			sb = Stdout.fplToAnyWhere(
				"Parameter validation failed, the name of %s cannot be empty.", 
				type.equals(DBStaticUtil.OBJ_TYPE_FUNC) ? "function" : "procedure");
			return sb;
		}
		
		// 返回
		return sb;
	}
	
	/**
	 * 校验 连接对象是否有效。主要是看 对象是否为 null
	 * @param conn 数据库连接对象
	 * @return 如果校验不通过会返回内容；如果校验通过返回空字符串。
	 */
	public static String validateParams(Connection conn) {
		
		// 定义一个返回结果
		String sb = "";
		
		// 如果为 null ，则提示异常消息
		if(conn==null) sb = "Parameter validation failed, the database connection object is null.";
		
		// 返回
		return sb;
	}
	
	/**
	 * 校验 SimpleDBData 对象是否为 null。主要是在使用前，看看它有没有初始化。
	 * @param sdb SimpleDBData 对象
	 * @return 如果校验不通过会返回内容；如果校验通过返回空字符串。
	 */
	public static String validateParams(SimpleDBData sdb) {
		
		// 定义一个返回结果
		String sb = "";
		
		// 如果为 null ，则提示异常消息
		if(sdb==null) sb = "Parameter validation failed, the SimpleDBData object cannot be null";
		
		// 返回
		return sb;
	}
	
	/**
	 * 校验 实体对象列表 是否有效。这里的实体指 带 @MyTableOrView 注解修饰的类对应的实例。
	 * <p>需要检查的内容如下：</p>
	 * <p>1、list 容器检查：实体列表是否为空？列表中的每个对象类型是否一致？每个对象是否为实体对象（有注解，且表信息齐全）？</p>
	 * <p>2、list 中对象的信息检查：实体对象是否有属性信息？有些人工写的实体，可能没有属性信息。</p>
	 * <p>3、list 中对象的信息检查：实体对象是否有设置唯一字段组 @MyIdGroup注解？唯一字段组的值是否为空？（因为 insert、update、delete 都依赖唯一字段组）</p>
	 * @param entityList 实体对象列表
	 * @return 如果校验不通过会返回内容；如果校验通过返回空字符串。
	 */
	public static String validateEntityList(List<?> entityList) {
		
		// 定义一个结果
		String sb = "";
		
		// ================================= 首先，对 List 容器进行检查
		
		// List 容器不能为空
		if(ListUtil.isEmptyList(entityList)) {
			sb = "Parameter validation failed, the entity list is empty.";
			return sb;
		}
		
		// List 容器中的每个对象类型必须一致，而且都有实体注解，有表信息。
		Class<?> firstClass = entityList.get(0).getClass();
		for(int i=0;i<entityList.size();i++) {
			// 当前对象
			Object currentObj = entityList.get(i);
			// 检测条件 
			if(currentObj==null
				|| firstClass!=currentObj.getClass()
				|| !AnnotationUtil.isAnnotationPresentBy(currentObj.getClass(), Arrays.asList(MyTableOrView.class), 1)
				|| StrUtil.isEmptyString(currentObj.getClass().getDeclaredAnnotation(MyTableOrView.class).name())) {
				sb = Stdout.fplToAnyWhere("Parameter validation failed, the %s object in the list is abnormal, "
						+ "it may have inconsistent types, "
						+ "may lack the MyTableOrView annotation, "
						+ "or may have no table information", (i+1));
				// 找到就跳出
				break;
			}
		}
		if(!StrUtil.isEmptyString(sb)) return sb;
		
		// ================================= 然后，list 中对象的信息检查：实体对象是否有属性信息？有些人工写的实体，可能没有属性信息
		for(int i=0;i<entityList.size();i++) {
			// 当前对象
			Object currentObj = entityList.get(i);
			// 当前对象的属性
			Field[] curObjFields = currentObj.getClass().getDeclaredFields();
			// 检测条件
			if(curObjFields==null || curObjFields.length<=0) {
				sb = Stdout.fplToAnyWhere("Parameter validation failed, the %s object in the list is abnormal, "
						+ "the entity object has no attribute information.", (i+1));
				// 找到就跳出
				break;
			}
		}
		if(!StrUtil.isEmptyString(sb)) return sb;
		
		// ================================= 然后，list 中对象的信息检查：实体对象是否有设置唯一字段组 @MyIdGroup注解？唯一字段组的值是否为空？
		for(int i=0;i<entityList.size();i++) {
			// 当前对象
			Object currentObj = entityList.get(i);
			// 当前对象的属性
			Field[] curObjFields = currentObj.getClass().getDeclaredFields();
			// 找出有 @MyIdGroup注解 的属性
			List<Field> idFileds = Arrays.asList(curObjFields).stream()
															.filter(field->field.isAnnotationPresent(MyIdGroup.class))
															.collect(Collectors.toList());
			// 如果没有 MyIdGroup 注解，则直接返回异常信息
			if(ListUtil.isEmptyList(idFileds)) {
				sb = Stdout.fplToAnyWhere("Parameter validation failed, the %s object in the list is abnormal, "
						+ "MyIdGroup annotation not found in the entity object.", (i+1));
				// 找到就跳出
				break;
			}
			
			// 有则继续检查，看看 唯一字段组的值是否为空
			long valNulCount = idFileds.stream()
										.filter(field->{
											try {
												// 为了避免 private 权限问题开放下。
												field.setAccessible(true);
												// 提取值
												Object fValue = field.get(currentObj);
												// 找出 值为空的属性。
												return fValue instanceof String ? fValue==null||((String)fValue).trim().length()<=0 : fValue==null ;
												
											} catch (Exception e) {
												// 如果抛出异常，则认为这个属性 异常。
												Stdout.mylogger.debug(Stdout.fplToAnyWhere("An exception occurred while "
														+ "extracting the value related to the internal field of the object. Field=%s, Object=%s", field, currentObj));
												Stdout.mylogger.debug(e+"");
												return true;
											}
										})
										.count();
			if(valNulCount>0) {
				sb = Stdout.fplToAnyWhere("Parameter validation failed, the %s object in the list is abnormal, "
						+ "Some values in the unique field group may be empty.", (i+1));
				// 找到就跳出
				break;
			}
			
		}
		
		// 返回
		return sb;
	}
	
	/**
	 * 检查 sql语句 是否 包含DDL关键字 以及违规的 DML关键字。
	 * <p>因为正常操作是不允许使用 create、drop 等DDL语句；以及在执行DML时，不允许混用其他DML语句。</p>
	 * @param preSql 一个待执行的sql语句
	 * @param type SQL语句类型，比如 select 、 insert 、 delete 、 update 四大类。参考：DBOperator 的 SQL_TYPE 常量
	 * @return 如果包含违规DML关键字 或者 包含 DDL 关键字，则false；否则校验通过，返回true
	 */
	public static boolean validateSQL(String preSql, String type) {
		// 检测
		return validateSQLDDL(preSql) && validateSQLDML(preSql, type);
	}
	
	/**
	 * 检查 sql语句 是否 包含DML关键字。比如包含(select、update、delete、insert、merge)这些，原则上是不允许包含的。
	 * <p>如果是select语句，则不能包含 update、delete、insert、merge 这些。如此类推</p>
	 * @param preSql 一个待执行的sql语句
	 * @param type SQL语句类型，比如 select 、 insert 、 delete 、 update 四大类。参考：DBStaticUtil 的 SQL_TYPE 常量
	 * @return 如果包含违规DML关键字，则false；否则校验通过，返回true
	 */
	public static boolean validateSQLDML(String preSql, String type) {
		
		// 定一个返回值
		boolean result = true;
		
		// 如果 preSql 是空，则直接返回 true
		if(StrUtil.isEmptyString(preSql)) {
			return result;
		}
		
		// 如果 type 不是指定的内容，则返回 false
		if(!DBStaticUtil.SQL_TYPE_LIST.contains(type)) {
			return false;
		}
		
		// =============== 后续处理
		String tmpSql = preSql.toLowerCase();
		List<String> tmpKeywords = new ArrayList<String>();
		
		//遍历出要过滤的关键字；
		for(int i=0;i<dmlKeyWords.length;i++) {
			if(type.equalsIgnoreCase(dmlKeyWords[i])) {
				continue;
			}else {
				tmpKeywords.add(dmlKeyWords[i]);
			}
		}
		
		//然后关键字过滤
		if(!ListUtil.isEmptyList(tmpKeywords)) {
			for(String s: tmpKeywords) {
				if(Pattern.matches("(.*[\\s;])?"+s+"\\s.*", tmpSql)) {
					result = false;
					break;
				}
			}
		}
		
		// 返回
		return result;
	}
	
	/**
	 * 检查 sql语句 是否 包含 DDL关键字。比如包含(create、alter、drop、truncate、comment、grant、revoke)这些，原则上是不允许包含的。
	 * @param preSql 一个待执行的sql语句
	 * @return 如果有包含 DDL 关键字，则为false ； 否则校验通过，返回true
	 */
	public static boolean validateSQLDDL(String preSql) {
		
		boolean result = true;
		
		//不为空才处理
		if(!StrUtil.isEmptyString(preSql)) {
			
			String tmpSql = preSql.toLowerCase();
			
			for(String s: ddlKeyWords) {
				if(Pattern.matches("(.*[\\s;])?"+s+"\\s.*", tmpSql)) {
					result = false;
					break;
				}
			}
			
		}
		
		return result;
	}
	
}
