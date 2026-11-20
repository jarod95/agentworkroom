package com.jarod.agentworkroom.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Response {
	
	/**
	 * 执行结果：0 成功 其余 失败
	 */
	private int code=0;
	/**
	 * 错误消息
	 */
	private String msg=null;
	/**
	 * 结果数据
	 */
	private Object data=null;
	
}