package org.ontoenrich.core;

public class TokenInfo {

	private String nodeStr;
	private String tag;
	private Integer beginIndex;
	private Integer endIndex;
	
	private TokenInfo() {
	}
	
	public TokenInfo (String nodeStr, String tag, Integer beginIndex,  Integer endIndex) {
		this();
		this.nodeStr = nodeStr;
		this.tag = tag;
		this.beginIndex = beginIndex;
		this.endIndex = endIndex;
	}
	
	// GETTERS AND SETTERS
	
	public String getNodeStr() {
		return nodeStr;
	}
	
	public void setNodeStr(String nodeStr) {
		this.nodeStr = nodeStr;
	}
	
	public String getTag() {
		return tag;
	}
	
	public void setTag(String tag) {
		this.tag = tag;
	}
	
	public Integer getBeginIndex() {
		return beginIndex;
	}
	
	public void setBeginIndex(Integer beginIndex) {
		this.beginIndex = beginIndex;
	}
	
	public Integer getEndIndex() {
		return endIndex;
	}
	
	public void setEndIndex(Integer endIndex) {
		this.endIndex = endIndex;
	}
	
}
