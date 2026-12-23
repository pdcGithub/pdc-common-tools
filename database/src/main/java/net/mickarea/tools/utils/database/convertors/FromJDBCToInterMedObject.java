/******************************************************************************************************

This file "FromJDBCToInterMedObject.java" is part of project "pdc-common-database" , which is belong to Michael Pang (It's Me).
In my license, all codes can be shared free of charge. 
However, if it is used for commercial purposes, I need to be notified.
Here is my email "pangdongcan@live.com"

Copyright (c) 2022 - 2026 Michael Pang.

*******************************************************************************************************/
package net.mickarea.tools.utils.database.convertors;

import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.ZonedDateTime;

/**
 * 这是一个用于 数据库JDBC映射对象 处理的工具类。这里的处理方向是 从 JDBC映射对象，转换为中间存储对象。
 * <p>比如：java.lang.Integer 转存为 BigDecimal </p>
 * @author Michael Pang (Dongcan Pang)
 * @since 2026年12月16日
 */
public final class FromJDBCToInterMedObject {
	
	/**
	 * 构造函数，私有。防止外部通过 new 创建实例
	 */
	private FromJDBCToInterMedObject() {
		
	}

	/**
	 * 根据从 JDBC 获取的原始数据对象，做一些类型转换，方便后续处理。如果是数字，统一转为 BigDecimal；时间统一处理为 Instant。
	 * 如果其它没有什么特殊性，则处理为原类型。对于Oracle数据库，这里有些特殊类型要处理。
	 * @param rs 结果集对象
	 * @param colIndex 列号 从 1 开始
	 * @return 转换后的中间存储对象
	 * @throws Exception 如果执行异常，直接抛出错误。可能的情况有：参数不在规定范围内，或者数据转换异常
	 */
	public static Object convert(ResultSet rs, int colIndex) throws Exception {
		
		// 首先赋值
		Object result = null;
		
		// 这里做一个简单的 ResultSet 参数校验
		if(rs==null || rs.isClosed()) throw new Exception("The parameter rs may be null or closed.");
		
		// 这里做一个简单的 colIndex 参数校验
		if(colIndex <= 0 || colIndex > rs.getMetaData().getColumnCount()) 
			throw new Exception("The parameter colIndex should be between 1 and the number of columns");
		
		// 先做默认赋值（如果这里提取不出来，会抛 SQLException 异常）
		result = rs.getObject(colIndex);
		
		// 如果本身就是null，则直接返回。======================================
		if(result==null) return result;
		
		// 如果是数字信息，则处理为 BigDecimal ================================
		// 比如 BigInteger, Integer , Long , Double 之类的。这么处理主要是为了方便 java bean 在写了非标准映类型时转换使用。
		if(result instanceof Number) {
			
			result = rs.getBigDecimal(colIndex);
			
			// 处理完直接返回
			return result;
		}
		
		// 如果是普通时间信息，则处理为 Instant 。=============================
		// 这里也是为了方便 java bean 在写了非标准映类型时转换使用。
		// JDBC 4.2+ 已原生支持 java.time
		if(result instanceof java.sql.Date || result instanceof java.sql.Time || result instanceof java.sql.Timestamp
			|| result instanceof java.time.LocalDate || result instanceof java.time.LocalTime || result instanceof java.time.LocalDateTime
			|| result instanceof java.time.OffsetTime || result instanceof java.time.OffsetDateTime
			|| result instanceof java.time.ZonedDateTime
			|| result instanceof java.time.Instant) {
			
			// 对于有时区的类型，需要先提取出时区。否则，可能丢失原始偏移量，导致时间信息错误
			if(result instanceof java.time.OffsetDateTime) {
				OffsetDateTime tmpTime = rs.getObject(colIndex, OffsetDateTime.class);
				result = tmpTime.toInstant();
				return result;
			}
			if(result instanceof java.time.OffsetTime) {
				OffsetTime tmpTime = rs.getObject(colIndex, OffsetTime.class);
				result = tmpTime.atDate(LocalDate.of(1970, 1, 1)).toInstant(); // 没有日期的话，补一个日期
				return result;
			}
			if(result instanceof java.time.ZonedDateTime) {
				ZonedDateTime tmpTime = rs.getObject(colIndex, ZonedDateTime.class);
				result = tmpTime.toInstant();
				return result;
			}
			
			// 先获取 java.sql.Timestamp 再转 Instant（对于无时区数据，在读取出时，会按照JVM的默认时区，进行一个时区转换）
			// 比如：'2012-12-21' 在东八区，会转换为 2012-12-20T16:00:00Z。这是带时区的UTC时间。
			result = rs.getTimestamp(colIndex).toInstant();
			
			// 处理完直接返回
			return result;
		}
		
		// 这里再处理下 Oracle JDBC 驱动的特殊类型=============================
		if(result.getClass().getTypeName().toLowerCase().startsWith("oracle")) {
			
			//对于 oracle 的 TIMESTAMP 类型，一律转为 Instant
			if(result instanceof oracle.sql.TIMESTAMP) {
				result = rs.getTimestamp(colIndex).toInstant();
			}
			
			//对于 oracle 的 ROWID 类型，一律转换为 String 类型
			if(result instanceof oracle.sql.ROWID) {
				result = ((oracle.sql.ROWID)result).stringValue();
			}
			
			//对于 oracle 的 OracleClob 类型，一律转换为 String 类型
			if(result instanceof oracle.jdbc.OracleClob) {
				oracle.jdbc.OracleClob tempClob = (oracle.jdbc.OracleClob)result;
				if(tempClob!=null) {
					result = tempClob.getSubString(1, (int)tempClob.length());
				}
			}
			
			//对于 oracle 的 OracleNClob 类型，一律转换为 String 类型
			if(result instanceof oracle.jdbc.OracleNClob) {
				oracle.jdbc.OracleNClob tempNClob = (oracle.jdbc.OracleNClob)result;
				if(tempNClob!=null) {
					result = tempNClob.getSubString(1, (int)tempNClob.length());
				}
			}
			
			//对于 oracle 的 OracleBlob 类型，一律转换为 byte[] 类型
			if(result instanceof oracle.jdbc.OracleBlob) {
				oracle.jdbc.OracleBlob blob = (oracle.jdbc.OracleBlob)result;
				if(blob!=null) {
					result = blob.getBytes(1, (int)blob.length());
				}
			}
			
			// 处理完直接返回
			return result;
		}
		
		// 返回结果
		return result;
	}
	
}
