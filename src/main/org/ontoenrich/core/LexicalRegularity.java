package org.ontoenrich.core;

import java.net.URI;
import java.util.HashSet;


// TODO: Auto-generated Javadoc
/**
 * The Class LexicalRegularity.
 */
public class LexicalRegularity implements Comparable<LexicalRegularity> {

	/**  The source ontology uri **/
	public URI sourceOntologyURI = null;
	
	/**  Label of the pattern (a sentence with word that are separated by blank). */
	public String strPattern = "";

	/**  Indicate if a pattern is a Label (class) of the ontology or not. */
	// TODO Change from Boolean to List<URI> and store the URIs of the classes that match with the regularity.
	public Boolean isAClass = null;

	/**  Information of the postag. */
	public String postag = null;

	/**  This set contains the labels where the pattern appears. */
	public HashSet<Label> idLabelsWhereItAppears = null;

	/**
	 * Instantiates a new lexical regularity.
	 *
	 * @param sourceOntologyURI src ontology URI
	 * @param strPattern the str pattern
	 * @param labelsWhereItAppears the labels where it appears
	 * @param isAClass the is A class
	 * @param postag the postag
	 */
	public LexicalRegularity(URI srcOntologyURI, String strPattern, HashSet<Label> labelsWhereItAppears, Boolean isAClass, String postag) {
		this.sourceOntologyURI = srcOntologyURI;
		this.strPattern = strPattern.trim();
		this.idLabelsWhereItAppears = labelsWhereItAppears;
		this.isAClass = isAClass;
		this.postag = postag;
	}
	
	/**
	 * Gets the source ontology URI.
	 *
	 * @return the str pattern
	 */
	public URI getSourceOntologyURI() {
		return sourceOntologyURI;
	}

	/**
	 * Gets the str pattern.
	 *
	 * @return the str pattern
	 */
	public String getStrPattern() {
		return strPattern;
	}



	/**
	 * Sets the str pattern.
	 *
	 * @param strPattern the new str pattern
	 */
	public void setStrPattern(String strPattern) {
		this.strPattern = strPattern;
	}



	/**
	 * Gets the checks if is A class.
	 *
	 * @return the checks if is A class
	 */
	public Boolean getIsAClass() {
		return isAClass;
	}



	/**
	 * Sets the checks if is A class.
	 *
	 * @param isAClass the new checks if is A class
	 */
	public void setIsAClass(Boolean isAClass) {
		this.isAClass = isAClass;
	}



	/**
	 * Gets the postag.
	 *
	 * @return the postag
	 */
	public String getPostag() {
		return postag;
	}



	/**
	 * Sets the postag.
	 *
	 * @param postag the new postag
	 */
	public void setPostag(String postag) {
		this.postag = postag;
	}



	/**
	 * Gets the id labels where it appears.
	 *
	 * @return the id labels where it appears
	 */
	public HashSet<Label> getIdLabelsWhereItAppears() {
		return idLabelsWhereItAppears;
	}



	/**
	 * Sets the id labels where it appears.
	 *
	 * @param idLabelsWhereItAppears the new id labels where it appears
	 */
	public void setIdLabelsWhereItAppears(HashSet<Label> idLabelsWhereItAppears) {
		this.idLabelsWhereItAppears = idLabelsWhereItAppears;
	}



	/**
	 * Compare two nodes according to the number of appearances in labels. First
	 * is the patter with lower appearances, and next the other.
	 *
	 * @param objPattern the obj pattern
	 * @return the int
	 */
	public int compareTo(LexicalRegularity objPattern) {

		final int BEFORE = -1;
		final int EQUAL = 0;
		final int AFTER = 1;

		if (this.idLabelsWhereItAppears.size() < objPattern.idLabelsWhereItAppears.size())
			return AFTER;
		if (this.idLabelsWhereItAppears.size() > objPattern.idLabelsWhereItAppears.size())
			return BEFORE;

		return EQUAL;

	}

	/**
	 * Expand classes with no consecutive tokens matches.
	 *
	 * @param le the le
	 */
	public void expandClassesWithNoConsecutiveTokensMatches(LexicalEnvironment le) {
		// TODO Improvements for the TFG.
		/* Add to the classes that exhibit the regularity others that contains the 
		 * tokens but not in a consecutive way.
		 */
	}
	
	/**
	 * To string.
	 *
	 * @return the string
	 */
	public String toString() {
		String str = "LexicalRegularity[" + this.strPattern
				+ ", LabelsWhereItAppears="
				+ this.idLabelsWhereItAppears.size() + ", IsAClass="
				+ this.isAClass + "]";
		return str;
	}

	
}

