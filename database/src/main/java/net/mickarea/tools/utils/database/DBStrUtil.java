/******************************************************************************************************

This file "DBStrUtil.java" is part of project "pdc-common-tools" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2023 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.utils.database;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Set;
import java.util.regex.Pattern;

import net.mickarea.tools.annotation.MyColumn;
import net.mickarea.tools.annotation.MyColumnIgnore;
import net.mickarea.tools.annotation.MyTableOrView;
import net.mickarea.tools.annotation.MyVirtualEntity;
import net.mickarea.tools.utils.AnnotationUtil;
import net.mickarea.tools.utils.Stdout;
import net.mickarea.tools.utils.StrUtil;

/**
 * <p>一个与数据库相关的字符串工具类</p>
 * <p>对于这个工具类，目前只能处理一般的命名方式比如字母、数字这些。如果有些特殊的命名，比如名字以下划线开头或者其它特殊字符，这个类是处理不了的</p>
 * @author Michael Pang (Dongcan Pang)
 * @since 2023年5月22日
 */
public final class DBStrUtil {
	
	/**
	 * 执行异常的一个返回结果
	 */
	public static final String EXEC_ERROR = "exec_error";

	/**
	 * 私有构造函数
	 */
	private DBStrUtil() {
		// TODO Auto-generated constructor stub
	}
	
	/**
	 * 根据传入的表名或者视图名，生成一个符合驼峰写法的类名。
	 * @param tabOrViewName 数据库中的表名或者视图名（表名可以有特殊字符和空白字符，内部会处理；但是不能有点号）
	 * @return 如果参数合规，则返回一个java类名（驼峰写法）；否则，返回一个空字符串。
	 */
	public static String genNameFromTableOrView(String tabOrViewName) {
		
		// 定义一个返回值
		String result = "";
		
		// 定义一个临时值用来转换。因为 tabOrViewName 不一定能立即符合要求
		//                        去掉空白字符并转小写。
		String tmpValue = StrUtil.removeAllBlankStrings(tabOrViewName).toLowerCase();
		
		// 如果真实值为空，或者有 "." 符号，则直接返回
		if(StrUtil.isEmptyString(tmpValue) || tmpValue.indexOf(".")>=0) return result;
		
		// 转驼峰写法，预定分隔符是 下划线
		result = StrUtil.makeHumpString(tmpValue, "_");
		
		// 返回
		return result;
	}
	
	/**
	 * 根据传入的表名或者视图名，以及包名，获取对应的数据库映射类名
	 * <p>注意：这里是根据字符结果，来查找一个对应的数据库表或视图的映射实体类。只有当类找到了，才会出结果。否则，都是返回空字符串。</p>
	 * @param tabOrViewName 数据库表名 或者 数据库视图名（表名可以有特殊字符和空白字符，内部会处理；但是不能有点号）
	 * @param pkgName 存放数据库映射类的包路径（包名可以有空白字符，内部会处理；另外包名可以有点号，也可以没有。多余的点号会去掉再匹配）
	 * @return 数据库映射类的类名
	 */
	public static String genNameFromTableOrView(String tabOrViewName, String pkgName) {
		
		// 定义一个返回值
		String result = "";
		
		// 首先 ========================= 处理表名。
		// 去掉空白字符并转小写。
		String tmpTabName = StrUtil.removeAllBlankStrings(tabOrViewName).toLowerCase();
		
		// 如果真实值为空，或者有 "." 符号，则直接返回
		if(StrUtil.isEmptyString(tmpTabName) || tmpTabName.indexOf(".")>=0) return result;
		
		// 然后 ========================= 处理包名（先去掉空白字符，然后把多余的点号去掉）
		String tmpPkgName = StrUtil.removeAllBlankStrings(pkgName).replaceAll("[\\.]{2,}", ".");
		// 头尾可能还有 点号。有则去掉
		if(tmpPkgName.startsWith(".")) tmpPkgName = tmpPkgName.length()>1 ? tmpPkgName.substring(1) : "";
		if(tmpPkgName.endsWith(".")) tmpPkgName = tmpPkgName.length()>1 ? tmpPkgName.substring(0, tmpPkgName.length()-1) : "";
		
		// 如果 包名为空，则直接返回
		if(StrUtil.isEmptyString(tmpPkgName)) return result;
		
		// 因为有时候，存在人工修改实体类信息的可能。所以，表和视图的名字，不一定完全等于 驼峰写法。
		// 建议直接搜索包内的实体类。然后，比对注解上的表和视图名字
		Set<Class<?>> clsSet = AnnotationUtil.getClassesByAnnotaion(tmpPkgName, MyTableOrView.class);
		
		// 如果没有内容，则直接返回
		if(clsSet==null || clsSet.size()<=0) return result;
		
		// 遍历查找，看看有没有一个 实体类它的表或者视图名 和 传入的一致（忽略大小写）
		Class<?> targetCls = Arrays.asList(clsSet.toArray(new Class<?>[0]))
								.stream()
								// 匹配注解的表或视图名，忽略大小写
								.filter(cls->tmpTabName.equalsIgnoreCase(cls.getDeclaredAnnotation(MyTableOrView.class).name()))
								.findFirst()
								.orElse(null);
		
		// 设置最终的 result
		if(targetCls!=null) result = targetCls.getTypeName();
		
		// 返回
		return result;
	}
	
	/**
	 * 根据传入的字段名，生成一个符合驼峰写法的属性名（属性名的驼峰写法，第一个字母是小写的）
	 * @param columnName 字段名（字段名可以有特殊字符和空白字符，内部会处理；但是不能有点号）
	 * @return 如果参数合规，则返回一个属性名（驼峰写法）；否则，返回一个空字符串。
	 */
	public static String genNameFromColumn(String columnName) {
		
		// 定义一个返回值
		String result = "";
		
		//传入的字段名，不能为空；不能带有"点"符号
		if(!StrUtil.isEmptyString(columnName) && !Pattern.matches(".*[\\.].*", columnName)) {
			String input = columnName.toLowerCase().replaceAll("[\\s]+", "");
			result = StrUtil.makeFirstCharLowerCase(StrUtil.makeHumpString(input, "_"));
		}
		
		// 返回
		return result;
	}
	
	/**
	 * 根据传入的字段名，数据库映射类，找到映射的属性名（属性名的驼峰写法，第一个字母是小写的）
	 * @param columnName 字段名（字段名可以有特殊字符和空白字符，内部会处理；但是不能有点号）
	 * @param clsName 数据库映射类（需要有 MyTableOrView 注解，或者 MyVirtualEntity 注解）
	 * @return 如果参数合规，则返回一个属性名（驼峰写法）；否则，返回一个空字符串。
	 */
	public static String genNameFromColumn(String columnName, Class<?> clsName) {
		
		// 定义一个返回值
		String result = "";
		
		// 表或者视图的字段名，去掉空白字符并转小写。
		String tmpColName = StrUtil.removeAllBlankStrings(columnName).toLowerCase();
		
		// 如果为空 或者 有点号，则直接返回
		if(StrUtil.isEmptyString(tmpColName) || tmpColName.indexOf(".")>=0) return result;
		
		// 如果传入的类，不是实体类，则直接返回
		if(!AnnotationUtil.isAnnotationPresentByOne(clsName, Arrays.asList(MyTableOrView.class, MyVirtualEntity.class))) return result;
		
		// 然后，搜索实体类内部。
		Field[] tmpFields = clsName.getDeclaredFields();
		
		// 如果 没有内部属性，则返回
		if(tmpFields==null || tmpFields.length<=0) return result;
		
		// 遍历一个结果
		Field tmpF = Arrays.asList(tmpFields)
						.stream()
						.filter(f->{
							// 属性必须被MyColumn注解，然后不能被MyColumnIgnore注解，然后"注解的字段名"与"入参"相同
							return f.isAnnotationPresent(MyColumn.class) 
									&& !f.isAnnotationPresent(MyColumnIgnore.class)
									&& tmpColName.equalsIgnoreCase(f.getDeclaredAnnotation(MyColumn.class).name());
						})
						.findFirst()
						.orElse(null);
		
		// 如果找到则赋值，否则不赋值
		if(tmpF!=null) result = tmpF.getName();
		
		// 返回
		return result;
	}
	
	/**
	 * 根据传入的字段名，生成一个符合驼峰写法的get方法名，比如：字段 col_1 会输出 getCol1。
	 * @param columnName 字段名（字段名可以有特殊字符和空白字符，内部会处理；但是不能有点号）
	 * @return 如果参数合规，则返回一个get方法名（驼峰写法）；否则，返回一个空字符串。
	 */
	public static String genGetterNameFromColumn(String columnName) {
		
		// 定义一个返回结果
		String result = "";
		
		// 先构建一个字段名对应的属性名。然后构建一个 getter 方法名
		String tmpAttrName = genNameFromColumn(columnName);
		
		// 如果属性名不为空，则拼接一个 get 前缀。拼接时，第一个字母要大写
		if(!StrUtil.isEmptyString(tmpAttrName)) result = "get" + StrUtil.makeFirstCharUpperCase(tmpAttrName);
		
		// 返回
		return result;
	}
	
	/**
	 * 根据传入的字段名，获取对应数据库映射类中 该字段属性的 get方法名
	 * @param columnName 字段名（字段名可以有特殊字符和空白字符，内部会处理；但是不能有点号）
	 * @param clsName 数据库映射类（需要有 MyTableOrView 注解，或者 MyVirtualEntity 注解）
	 * @return 如果参数合规，则返回一个get方法名（驼峰写法）；否则，返回一个空字符串。
	 */
	public static String genGetterNameFromColumn(String columnName, Class<?> clsName) {
		String result = "";
		if(!StrUtil.isEmptyString(columnName) && clsName!=null) {
			//先获取该字段对应的属性名
			String propertyName = genNameFromColumn(columnName, clsName);
			if(!StrUtil.isEmptyString(propertyName)) {
				//拼接get前缀
				result = "get"+StrUtil.makeFirstCharUpperCase(propertyName);
			}
		}
		return result;
	}
	
	/**
	 * 根据传入的字段名，生成一个符合驼峰写法的 set 方法名，比如：字段 col_1 会输出 setCol1。
	 * @param columnName 字段名（字段名可以有特殊字符和空白字符，内部会处理；但是不能有点号）
	 * @return 如果参数合规，则返回一个 set方法名（驼峰写法）；否则，返回一个空字符串。
	 */
	public static String genSetterNameFromColumn(String columnName) {
		
		// 定义一个返回结果
		String result = "";
		
		// 先构建一个字段名对应的属性名。然后构建一个 getter 方法名
		String tmpAttrName = genNameFromColumn(columnName);
		
		// 如果属性名不为空，则拼接一个 set 前缀。拼接时，第一个字母要大写
		if(!StrUtil.isEmptyString(tmpAttrName)) result = "set" + StrUtil.makeFirstCharUpperCase(tmpAttrName);
		
		// 返回
		return result;
		
	}
	
	/**
	 * 根据传入的字段名，获取对应数据库映射类中 该字段属性的 set 方法名
	 * @param columnName 字段名（字段名可以有特殊字符和空白字符，内部会处理；但是不能有点号）
	 * @param clsName 数据库映射类（需要有 MyTableOrView 注解，或者 MyVirtualEntity 注解）
	 * @return 如果参数合规，则返回一个 set方法名（驼峰写法）；否则，返回一个空字符串。
	 */
	public static String genSetterNameFromColumn(String columnName, Class<?> clsName) {
		String result = "";
		if(!StrUtil.isEmptyString(columnName) && clsName!=null) {
			//先获取该字段对应的属性名
			String propertyName = genNameFromColumn(columnName, clsName);
			if(!StrUtil.isEmptyString(propertyName)) {
				//拼接get前缀
				result = "set"+StrUtil.makeFirstCharUpperCase(propertyName);
			}
		}
		return result;
	}
	
	/**
	 * 根据传入数据库映射的对象类，获取它对应的表名或者视图名。（需要在对象类添加注解MyTableOrView，才能获取到信息）
	 * @param cls 数据库映射对象类
	 * @return 如果参数合规，则返回一个 表名或者视图名；否则，返回一个空字符串。
	 */
	public static String parseClassNameToTableOrViewName(Class<?> cls) {
		
		// 定义一个返回结果
		String result = "";
		
		// 如果 cls 不是实体类，则不处理
		if(cls==null || !cls.isAnnotationPresent(MyTableOrView.class)) return result;
		
		// 获取实际的表信息
		if(!StrUtil.isEmptyString(cls.getAnnotation(MyTableOrView.class).name())) {
			result = cls.getAnnotation(MyTableOrView.class).name();
		}
		
		// 返回
		return result ;
	}
	
	/**
	 * 根据传入数据库映射的对象类名称，获取它对应的表名或者视图名。（需要在对象类添加注解MyTableOrView，才能获取到信息）
	 * @param clsName 数据库映射对象类 的名称，比如：net.test.pool.TestA 这样
	 * @return 如果参数合规，则返回一个 表名或者视图名；否则，返回一个空字符串。
	 */
	public static String parseClassNameToTableOrViewName(String clsName) {
		String result = "";
		if(!StrUtil.isEmptyString(clsName)) {
			try {
				Class<?> cls = Class.forName(clsName);
				result = parseClassNameToTableOrViewName(cls);
			} catch (Exception e) {
				Stdout.pl(e);
			}
		}
		return result;
	}
	
	/**
	 * 根据传入数据库映射的对象类 和 属性名称，获取它对应的数据库字段名。
	 * @param cls 数据库映射的对象类。需要有 MyTableOrView 注解，或者 MyVirtualEntity 注解
	 * @param propertyName 属性名称 需要有 MyColumn 注解，但是没有 MyColumnIgnore 注解。
	 * @return 如果参数合规，则返回一个字段名；否则，返回一个空字符串。
	 */
	public static String parsePropertyNameToColumnName(Class<?> cls, String propertyName) {
		
		// 定义一个返回结果
		String result = "";
		
		// 先检查 cls 是否为实体类。如果不是实体类，直接返回
		if(cls==null 
			|| !AnnotationUtil.isAnnotationPresentByOne(cls, Arrays.asList(MyTableOrView.class, MyVirtualEntity.class))) return result;
		
		// 处理属性名
		String tmpPropName = StrUtil.removeAllBlankStrings(propertyName);
		
		// 如果属性名为空，则直接返回
		if(StrUtil.isEmptyString(tmpPropName)) return result;
		
		// 提取 类内的全部属性
		Field[] fields = cls.getDeclaredFields();
		
		// 如果没有属性，则返回
		if(fields==null || fields.length<=0) return result;
		
		// 然后开始匹配
		String tmpResult = Arrays.asList(fields)
						.stream()
						// 找出属性名匹配，并且有指定注解的属性
						.filter(f-> tmpPropName.equals(f.getName()) 
								&& f.isAnnotationPresent(MyColumn.class) 
								&& !f.isAnnotationPresent(MyColumnIgnore.class))
						// 找到的属性，不一定有完整的字段信息。要把 null 或者 "" 处理下
						.map(f->StrUtil.removeAllBlankStrings(f.getDeclaredAnnotation(MyColumn.class).name()))
						// 取第一个
						.findFirst()
						// 找不到则为 "" 字符串
						.orElse("");
		
		// 如果有则赋值
		if(tmpResult!=null) result = tmpResult;
		
		// 返回
		return result;
	}
	
	/**
	 * 根据传入数据库映射的对象类名称 和 属性名称，获取它对应的数据库字段名。（需要在对象类添加注解 MyColumn，才能获取到信息）
	 * @param clsName 数据库映射的对象类名称。需要有 MyTableOrView 注解，或者 MyVirtualEntity 注解
	 * @param propertyName 属性名称 需要有 MyColumn 注解，但是没有 MyColumnIgnore 注解。
	 * @return 如果参数合规，则返回一个字段名；否则，返回一个空字符串。
	 */
	public static String parsePropertyNameToColumnName(String clsName, String propertyName) {
		String result = "";
		if(!StrUtil.isEmptyString(clsName) && !StrUtil.isEmptyString(propertyName)) {
			try {
				Class<?> cls = Class.forName(clsName);
				result = parsePropertyNameToColumnName(cls, propertyName);
			} catch (Exception e) {
				Stdout.pl(e);
			}
		}
		return result;
	}
	
	/**
	 * 根据 数据库映射类的 getter方法名，获取它的数据库字段名
	 * @param cls 数据库映射类。需要有 MyTableOrView 注解，或者 MyVirtualEntity 注解
	 * @param getterName getter方法名称
	 * @return 如果参数合规，则返回一个字段名；否则，返回一个空字符串。
	 */
	public static String parseGetterNameToColumnName(Class<?> cls, String getterName) {
		
		// 定义返回结果
		String result = "";
		
		// 如果 cls 不是实体类，则直接返回
		if(cls==null 
			|| !AnnotationUtil.isAnnotationPresentByOne(cls, Arrays.asList(MyTableOrView.class, MyVirtualEntity.class))) return result;
		
		// 如果 getterName 为空，或者不是 get 开头的内容，则直接返回
		String tmpGName = StrUtil.removeAllBlankStrings(getterName);
		if(StrUtil.isEmptyString(tmpGName) 
			|| tmpGName.length()<=3 
			|| !tmpGName.startsWith("get")) return result;
		
		// 获取属性信息 去掉get前缀后，剩下的内容 首字母要小写
		String tmpPropName = StrUtil.makeFirstCharLowerCase(tmpGName.substring(3));
		
		// 调用其它方法 进行处理
		result = parsePropertyNameToColumnName(cls, tmpPropName);
		
		// 返回
		return result ;
	}
	
	/**
	 * 根据 数据库映射类的 getter方法名，获取它的数据库字段名
	 * @param clsName 数据库映射的对象类名称。需要有 MyTableOrView 注解，或者 MyVirtualEntity 注解
	 * @param getterName getter方法名称
	 * @return 如果参数合规，则返回一个字段名；否则，返回一个空字符串。
	 */
	public static String parseGetterNameToColumnName(String clsName, String getterName) {
		
		// 定义一个返回结果
		String result = "";
		
		// 首先，检查 clsName 是否为实体类。
		try {
			// 如果不是一个合法的类，这里会抛出异常
			Class<?> cls = Class.forName(clsName);
			// 再调用其它方法，转换信息
			result = parseGetterNameToColumnName(cls, getterName);
			
		} catch (Exception e) {
			// 记录异常
			Stdout.pl(e);
		}
		
		// 返回
		return result ;
	}
	
	/**
	 * 根据 数据库映射类的 setter方法名，获取它的数据库字段名
	 * @param cls 数据库映射类。需要有 MyTableOrView 注解，或者 MyVirtualEntity 注解
	 * @param setterName setter方法名称
	 * @return 如果参数合规，则返回一个字段名；否则，返回一个空字符串。
	 */
	public static String parseSetterNameToColumnName(Class<?> cls, String setterName) {
		
		// 定义返回结果
		String result = "";
		
		// 如果 cls 不是实体类，则直接返回
		if(cls==null 
			|| !AnnotationUtil.isAnnotationPresentByOne(cls, Arrays.asList(MyTableOrView.class, MyVirtualEntity.class))) return result;
		
		// 如果 setterName 为空，或者不是 set 开头的内容，则直接返回
		String tmpSName = StrUtil.removeAllBlankStrings(setterName);
		if(StrUtil.isEmptyString(tmpSName) 
			|| tmpSName.length()<=3 
			|| !tmpSName.startsWith("set")) return result;
		
		// 获取属性信息 去掉get前缀后，剩下的内容 首字母要小写
		String tmpPropName = StrUtil.makeFirstCharLowerCase(tmpSName.substring(3));
		
		// 调用其它方法 进行处理
		result = parsePropertyNameToColumnName(cls, tmpPropName);
		
		// 返回
		return result ;
		
	}
	
	/**
	 * 根据 数据库映射类的 setter方法名，获取它的数据库字段名
	 * @param clsName 数据库映射的对象类名称。需要有 MyTableOrView 注解，或者 MyVirtualEntity 注解
	 * @param setterName setter方法名称
	 * @return 如果参数合规，则返回一个字段名；否则，返回一个空字符串。
	 */
	public static String parseSetterNameToColumnName(String clsName, String setterName) {
		
		// 定义一个返回结果
		String result = "";
		
		// 首先，检查 clsName 是否为实体类。
		try {
			// 如果不是一个合法的类，这里会抛出异常
			Class<?> cls = Class.forName(clsName);
			// 再调用其它方法，转换信息
			result = parseSetterNameToColumnName(cls, setterName);
			
		} catch (Exception e) {
			// 记录异常
			Stdout.pl(e);
		}
		
		// 返回
		return result ;
		
	}
	
	/**
	 * 根据 数据库表 映射的 Java Bean 类，获取第一个有效列的字段名。即带 MyColumn 注解，且不带 MyColumnIgnore 注解，且 name 信息不为空。
	 * 如果，按照bean的属性顺序第一个不是有效字段，则往后继续查找，直到最后一个。
	 * @param cls 数据库映射对象类。需要有 MyTableOrView 注解，或者 MyVirtualEntity 注解
	 * @return 该类映射表对应的第一个字段名；如果出问题，会返回 一个 'exec_error' 字符串
	 */
	public static String getFirstColumnFromBeanClass(Class<?> cls) {
		
		//定义默认结果
		String result = EXEC_ERROR;
		
		// 首先检查 cls 是否为 实体类。如果不是实体映射类，则不处理。
		if(cls==null 
			|| !AnnotationUtil.isAnnotationPresentByOne(cls, Arrays.asList(MyTableOrView.class, MyVirtualEntity.class))) return result;
		
		// 然后 检查 是否有内部属性。如果没有，则不处理
		Field[] fields = cls.getDeclaredFields();
		if(fields==null || fields.length<=0) return result;
		
		// 通过 流遍历，找出一个合格的 属性。也可能没有。
		String tmpColName = Arrays.asList(fields)
								.stream()
								// 找出 带 MyColumn 注解，但是 不带 MyColumnIgnore 注解的属性。
								// 同时，这个属性还需要有字段内容。即 name 信息不能为空
								.filter(f -> f.isAnnotationPresent(MyColumn.class) 
												&& !f.isAnnotationPresent(MyColumnIgnore.class)
												&& !StrUtil.isEmptyString(f.getDeclaredAnnotation(MyColumn.class).name()))
								// 从 Field 属性，提取 MyColumn 注解上
								.map(f->f.getDeclaredAnnotation(MyColumn.class).name())
								.findFirst()
								.orElse(null);
		
		// 如果找不到，则不处理
		if(StrUtil.isEmptyString(tmpColName)) return result;
		
		// 找到了，则赋值，并返回
		result = tmpColName;
		
		//返回
		return result;
	}
	
}
