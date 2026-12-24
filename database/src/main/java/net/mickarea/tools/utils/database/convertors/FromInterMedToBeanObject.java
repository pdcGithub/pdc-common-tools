/******************************************************************************************************

This file "FromInterMedToBeanObject.java" is part of project "pdc-common-database" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2022 - 2026 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.utils.database.convertors;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.DoubleAccumulator;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.concurrent.atomic.LongAccumulator;
import java.util.concurrent.atomic.LongAdder;

import net.mickarea.tools.utils.Stdout;

/**
 * 这是一个用于 中间转储对象 处理的工具类。这里的处理方向是 从 中间存储对象 转换为 Java Bean 实际定义的对象数据类型。
 * 比如：中间对象 BigDecimal 转为 Integer
 * <p>目标类型，一般都是引用类型。但有可能是基础数据类型（byte, short, int, long, float, double ,char, boolean 这8个）。它们的类是 xxx.class ，比如：int.class</p>
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年12月18日
 */
public class FromInterMedToBeanObject {
	
	/**
	 * 这是 Java 的 8个 基础数据类型。因为 Number 接口，它只能判断到 引用类型，基础类型它判断不了。所以，增加一个 基础类型的list来判断
	 * <p>另外，这个列表是只读的</p>
	 */
	public static final List<Class<?>> BASIC_TYPES = 
		Arrays.asList(byte.class, short.class, int.class, long.class, float.class, double.class, char.class, boolean.class);

	/**
	 * 构造函数，私有。防止外部通过 new 创建实例
	 */
	private FromInterMedToBeanObject() {
		
	}
	
	/**
	 * 这里做的转换处理是 从 中间转存对象 转换为 目标类型的对象。这个目标对象类型，可能为引用类型，也可能是基础类型。
	 * <p>对于中间转存对象的数据类型，主要是：Boolean、BigDecimal、Instant、byte[]、String 几个。没有专门处理的类型，会返回自己本身</p>
	 * @param interMedObj 中间转储对象。比如：BigDecimal, null, 等等
	 * @param targetType 转换用的 目标数据类型。比如：Integer.class, int.class 等等
	 * @return 如果 interMedObj 为 null，则返回 null。其它则根据 targetType 来进行数据转换。一些没过滤到的类型，会返回本身。如果数据不吻合，则在 setter 方法设置值时，就会抛出异常
	 * @throws Exception 一些其它异常
	 * @throws ClassCastException 如果数据转换过程中发生异常，则抛出此异常。
	 * @throws IllegalArgumentException 如果入参有问题，则抛出此异常
	 */
	public static Object convert(Object interMedObj, Class<?> targetType) throws IllegalArgumentException, ClassCastException, Exception {
		
		// 首先做 参数校验（interMedObj 可以为 null，但是 targetType 必须有内容）
		if(targetType==null) throw new IllegalArgumentException("Parameter targetType cannot be null");
		
		// 如果 interMedObj 为 null，则直接返回 null
		if(interMedObj==null) return null;
		
		// 如果 中间类型 和 目标类型 一致，则直接返回中间类型
		if(interMedObj.getClass().equals(targetType)) return interMedObj;
		
		// 预设结果。如果是一些特殊类型，它没有通用转换，就JDBC原始类型保留返回就行了。
		Object result = interMedObj;
		
		// ============== 类型转换（主要区分：数值（数字+布尔）、时间、字符串（字符+字节byte[]）、空间（字节byte[]）、以及其它）
		//                下面的处理是逻辑上的分解，不是单独的API。前面已经处理好参数了，后面不用在子函数里面做参数校验
		
		try {
			// 对于布尔值类型的转换
			if(interMedObj instanceof Boolean) return convertBooleanToOthers((Boolean)interMedObj, targetType);
			
			// 对于数值类型的转换
			if(interMedObj instanceof BigDecimal) return convertBigDecimalToOthers((BigDecimal)interMedObj, targetType);
			
			// 对于时间类型的转换
			if(interMedObj instanceof Instant) return convertInstantToOthers((Instant)interMedObj, targetType);
			
			// 对于字节类型的转换（字节可能是字节流，也可能是空间对象）
			if(interMedObj instanceof byte[]) return convertByteArrToOthers((byte[])interMedObj, targetType);
			
			// 对于字符型数据的转换（考虑到字符信息可能转为其它对象，这里保留一个处理）
			if(interMedObj instanceof String) return convertStringToOthers((String)interMedObj, targetType);
			
		} catch (Exception e) {
			// 这里把异常信息包装一下，再统一抛出
			throw new ClassCastException(
				Stdout.fplToAnyWhere("Unable to convert data %s to type %s. details: %s", interMedObj, targetType, e));
		}
		
		// 返回结果
		return result;
	}
	
	/**
	 * 这是数据转换处理的一个分支，从 Boolean 类型的数据 转为 targetType。对于 Boolean 类型，它只能转 Boolean、boolean、数值、字符串。
	 * <p>对于参数为null值，targetType和interMedObj类型一致，这些已经在主函数处理了。</p>
	 * @throws Exception 如果转换出错，或者目标类型不符合预期，则抛出异常。
	 */
	private static Object convertBooleanToOthers(Boolean interMedObj, Class<?> targetType) throws Exception {
		
		// 定义默认的返回结果
		Object result = interMedObj;
		
		// 转为 BigDecimal 对象，方便数值处理
		BigDecimal tmpData = interMedObj.booleanValue() ? new BigDecimal("1") : new BigDecimal("0");
		
		// ===================================== 先处理基础数据类型。
		//                                       虽然 Boolean 数据对应 布尔值 和 数值的1、0。但是，数值1、0，也是可以转换为其它数据的
		if(BASIC_TYPES.contains(targetType)) {
			// 这里以 java 类型名为判断依据
			switch(targetType.getTypeName()) {
			case "byte":
				result = tmpData.byteValue();
				break;
			case "short":
				result = tmpData.shortValue();
				break;
			case "int":
				result = tmpData.intValue();
				break;
			case "long":
				result = tmpData.longValue();
				break;
			case "float":
				result = tmpData.floatValue();
				break;
			case "double":
				result = tmpData.doubleValue();
				break;
			case "char":
				result = (char)(tmpData.intValue());
				break;
			case "boolean": // Boolean 对象是可以直接转 boolean 的。这里 interMedObj 不会为null，也就不会空指针
				result = interMedObj.booleanValue();
				break;
			}
			// 返回
			return result;
		}
		
		// ===================================== 然后处理引用类型（这里不是核心函数，不做过多的处理，能转发给其它函数，则转发）
		
		// 如果 是数值处理，则转发给 BigDecimal 的处理函数。
		// 这里限制了 Number ，所以后面，要补上 Character 和 String 
		if(Number.class.isAssignableFrom(targetType)) return convertBigDecimalToOthers(tmpData, targetType);
		
		// 如果 转换的目标是字符串，则返回字符串
		if(String.class.equals(targetType)) return interMedObj.toString();
		
		// 如果 是 Character ，则转换
		if(Character.class.equals(targetType)) return new Character((char)(tmpData.intValue()));
		
		// ===================== 它一些没过滤到的类型，会返回本身。如果数据不吻合，则在 setter 方法设置值时，就会抛出异常
		
		// 返回
		return result;
	}
	
	/**
	 * 这是数据转换处理的一个分支，从 BigDecimal 类型的数据 转为 targetType。
	 * <p>对于参数为null值，targetType和interMedObj类型一致，这些已经在主函数处理了。</p>
	 * @throws Exception 如果转换出错，或者目标类型不符合预期，则抛出异常。
	 */
	private static Object convertBigDecimalToOthers(BigDecimal interMedObj, Class<?> targetType) throws Exception {
		
		// 定义默认的返回结果
		Object result = interMedObj;
		
		// ===================================== 先处理基础数据类型。
		if(BASIC_TYPES.contains(targetType)) {
			// 这里以 java 类型名为判断依据
			switch(targetType.getTypeName()) {
			case "byte":
				result = interMedObj.byteValue();
				break;
			case "short":
				result = interMedObj.shortValue();
				break;
			case "int":
				result = interMedObj.intValue();
				break;
			case "long":
				result = interMedObj.longValue();
				break;
			case "float":
				result = interMedObj.floatValue();
				break;
			case "double":
				result = interMedObj.doubleValue();
				break;
			case "char":
				result = (char)(interMedObj.intValue());
				break;
			case "boolean": // 对于数值转布尔值，大于0为 true，小于等于0 为 false
				result = interMedObj.intValue()>0 ? true : false;
				break;
			}
			// 返回
			return result;
		}
		
		// ===================================== 然后处理引用类型（这里主要是数值的引用类型 + Character + Boolean + String）
		//                                       对于 Number 接口，下面大概有 14 种类型要处理。
		//                                       上面已经处理了基础类型，到这里就是引用类型了，不用额外 if 判断
		switch(targetType.getTypeName()) {
		case "java.lang.Byte":
			result = new Byte(interMedObj.byteValue());
			break;
		case "java.lang.Short":
			result = new Short(interMedObj.shortValue());
			break;
		case "java.lang.Integer":
			result = new Integer(interMedObj.intValue());
			break;
		case "java.lang.Long":
			result = new Long(interMedObj.longValue());
			break;
		case "java.lang.Float":
			result = new Float(interMedObj.floatValue());
			break;
		case "java.lang.Double":
			result = new Double(interMedObj.doubleValue());
			break;
		case "java.math.BigInteger": // 对于 BigDecimal 类型，它在 主函数处理了。因为 interMedObj 的类型 和 targetType 一致
			result = interMedObj.toBigInteger();
			break;
		case "java.util.concurrent.atomic.AtomicInteger":  // concurrent 包里面的是 并发原子类。
			result = new AtomicInteger(interMedObj.intValue());
			break;
		case "java.util.concurrent.atomic.AtomicLong":
			result = new AtomicLong(interMedObj.longValue());
			break;
		case "java.util.concurrent.atomic.DoubleAccumulator": 
			// 它用于在多线程环境下，通过一个自定义函数来维护一个不断更新的 double 值
			// 这里 我把BigDecimal 当作起始值对它进行初始化 
			result = new DoubleAccumulator((x,y)->x+y, interMedObj.doubleValue());
			break;
		case "java.util.concurrent.atomic.DoubleAdder":
			// DoubleAdder 本质上是 DoubleAccumulator 的一个特化版本，专门用于求和场景。它内部已经固定了累加规则（加法），
			DoubleAdder dAdd = new DoubleAdder();
			dAdd.add(interMedObj.doubleValue()); // 设置一个初始值
			result = dAdd;
			break;
		case "java.util.concurrent.atomic.LongAccumulator":
			// 它用于在多线程环境下，通过一个自定义函数来维护一个不断更新的 long 值
			// 这里 我把BigDecimal 当作起始值对它进行初始化 
			result = new LongAccumulator((x,y)->x+y, interMedObj.longValue());
			break;
		case "java.util.concurrent.atomic.LongAdder":
			// LongAdder 本质上是 LongAccumulator 的一个特化版本，专门用于求和场景。它内部已经固定了累加规则（加法），
			LongAdder lAdd = new LongAdder();
			lAdd.add(interMedObj.longValue());
			result = lAdd;
			break;
		case "java.lang.Character":
			result = new Character((char)(interMedObj.intValue()));
			break;
		case "java.lang.Boolean":
			result = new Boolean(interMedObj.intValue()>0 ? true : false);
			break;
		case "java.lang.String":
			result = interMedObj.toString();
			break;
		}
		
		// ===================== 它一些没过滤到的类型，会返回本身。如果数据不吻合，则在 setter 方法设置值时，就会抛出异常
		
		// 返回
		return result;
	}
	
	/**
	 * 这是数据转换处理的一个分支，从 Instant 类型的数据 转为 targetType。
	 * 对于带时区的数据库时间，已经在转 Instant 时处理了正确的时区。
	 * 所以这里的Instant值就是一个UTC标准时间（如果时间转换需要时区信息，这里会以 ZoneId.systemDefault() 来处理）
	 * <p>对于参数为null值，targetType和interMedObj类型一致，这些已经在主函数处理了。</p>
	 * @throws Exception 如果转换出错，或者目标类型不符合预期，则抛出异常。
	 */
	private static Object convertInstantToOthers(Instant interMedObj, Class<?> targetType) throws Exception {

		// 定义默认的返回结果
		Object result = interMedObj;
		
		// ===================================== 对于时间类型，不要转数值或者其它东西，就是处理为时间对象就行了。
		//                                       Java 8 中，时间类型分布在 java.sql.* , java.util.* , java.time.* 3个包下面。现在一个个处理
		//                                       对于 Instant 对象，在主函数处理了。
		switch(targetType.getTypeName()) {
		case "java.sql.Date": // java.sql.* 包 （这些数据不带时区，所以要经过 Local 类转换）
			result = java.sql.Date.valueOf(interMedObj.atZone(ZoneId.systemDefault()).toLocalDate());
			break;
		case "java.sql.Time":
			result = java.sql.Time.valueOf(interMedObj.atZone(ZoneId.systemDefault()).toLocalTime());
			break;
		case "java.sql.Timestamp":
			result = java.sql.Timestamp.from(interMedObj);
			break;
		case "java.util.Date": // java.util.* 包（这些数据不带时区）
			result = java.util.Date.from(interMedObj); 
			break;
		case "java.util.Calendar": // Calendar 是带时区的。它内部持有一个 TimeZone 对象
			result = (java.util.Calendar)java.util.GregorianCalendar.from(ZonedDateTime.ofInstant(interMedObj, ZoneId.systemDefault()));
			break;
		case "java.util.GregorianCalendar": // GregorianCalendar 是 Calendar 的子类
			result = java.util.GregorianCalendar.from(ZonedDateTime.ofInstant(interMedObj, ZoneId.systemDefault()));
			break;
		case "java.time.LocalDate": // java.time.* 包
			result = java.time.LocalDateTime.ofInstant(interMedObj, ZoneId.systemDefault()).toLocalDate();
			break;
		case "java.time.LocalTime":
			result = java.time.LocalDateTime.ofInstant(interMedObj, ZoneId.systemDefault()).toLocalTime();
			break;
		case "java.time.LocalDateTime":
			result = java.time.LocalDateTime.ofInstant(interMedObj, ZoneId.systemDefault());
			break;
		case "java.time.Year": // 一些不常用的特殊时间类型
			result = java.time.Year.of(java.time.LocalDateTime.ofInstant(interMedObj, ZoneId.systemDefault()).toLocalDate().getYear());
			break;
		case "java.time.YearMonth":
			result = java.time.YearMonth.from(java.time.LocalDateTime.ofInstant(interMedObj, ZoneId.systemDefault()));
			break;
		case "java.time.MonthDay":
			result = java.time.MonthDay.from(java.time.LocalDateTime.ofInstant(interMedObj, ZoneId.systemDefault()));
			break;
		case "java.time.OffsetTime":
			result = java.time.ZonedDateTime.ofInstant(interMedObj, ZoneId.systemDefault()).toOffsetDateTime().toOffsetTime();
			break;
		case "java.time.OffsetDateTime":
			result = java.time.ZonedDateTime.ofInstant(interMedObj, ZoneId.systemDefault()).toOffsetDateTime();
			break;
		case "java.time.ZonedDateTime":
			result = java.time.ZonedDateTime.ofInstant(interMedObj, ZoneId.systemDefault());
			break;
		}
		
		// ===================== 它一些没过滤到的类型，会返回本身。如果数据不吻合，则在 setter 方法设置值时，就会抛出异常
		
		// 返回
		return result;
	}
	
	/**
	 * 这是数据转换处理的一个分支，从 byte[] 类型的数据 转为 targetType。
	 * 因为字节流的处理每一个数据、每一个种类的对象都不一样，所以保留 byte[] 让业务功能去转换比较好
	 * <p>对于参数为null值，targetType和interMedObj类型一致，这些已经在主函数处理了。</p>
	 * @throws Exception 如果转换出错，或者目标类型不符合预期，则抛出异常。
	 */
	private static Object convertByteArrToOthers(byte[] interMedObj, Class<?> targetType) throws Exception {

		// 定义默认的返回结果
		Object result = interMedObj;
		
		// ============= 对于 byte[] 数组呢，一般都是一些二进制的数据。
		//               因为字节流的处理每一个数据、每一个种类的对象都不一样，所以保留 byte[] 让业务功能去转换比较好
		
		// ============= 它一些没过滤到的类型，会返回本身。如果数据不吻合，则在 setter 方法设置值时，就会抛出异常
		
		// 返回
		return result;
	}
	
	/**
	 * 这是数据转换处理的一个分支，从 String 类型的数据 转为 targetType。
	 * <p>对于参数为null值，targetType和interMedObj类型一致，这些已经在主函数处理了。</p>
	 * @throws Exception 如果转换出错，或者目标类型不符合预期，则抛出异常。
	 */
	private static Object convertStringToOthers(String interMedObj, Class<?> targetType) throws Exception {

		// 定义默认的返回结果
		Object result = interMedObj;
		
		// ============= 这里 利用 StrUtil 的工具 做一个简单的转换。正常来说，数据库的字符串数据 是不应该转为其它数据的。
		
		// ============= 它一些没过滤到的类型，会返回本身。如果数据不吻合，则在 setter 方法设置值时，就会抛出异常
		
		// 返回
		return result;
	}
	
}
