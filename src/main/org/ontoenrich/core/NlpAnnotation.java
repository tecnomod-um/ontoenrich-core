package org.ontoenrich.core;

public class NlpAnnotation {

	private Integer beginPosition;
	private Integer endPosition;
	private String lemma;
	private String tag;
	
	public NlpAnnotation ( ) {		
	}
	
	public NlpAnnotation ( Integer beginPosition, Integer endPosition, String lemma, String tag ) {
		this();
		this.beginPosition = beginPosition;
		this.endPosition = endPosition;
		this.lemma = lemma;
		this.tag = tag;
	}
	
	// GETTERS AND SETTERS
	
	public Integer getBeginPosition() {
		return beginPosition;
	}
	
	public void setBeginPosition(Integer beginPosition) {
		this.beginPosition = beginPosition;
	}
	
	public Integer getEndPosition() {
		return endPosition;
	}
	
	public void setEndPosition(Integer endPosition) {
		this.endPosition = endPosition;
	}
	
	public String getLemma() {
		return lemma;
	}
	
	public void setLemma(String lemma) {
		this.lemma = lemma;
	}
	
	public String getTag() {
		return tag;
	}
	
	public void setTag(String tag) {
		this.tag = tag;
	}
	
}
