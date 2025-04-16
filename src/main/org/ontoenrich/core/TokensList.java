package org.ontoenrich.core;

import java.util.Arrays;
import java.util.LinkedList;

public class TokensList extends LinkedList<String> {
	
	private static final long serialVersionUID = 1L;

	public TokensList () {
		super();
	}
	
	public TokensList ( String[] tokens ) {
		super(Arrays.asList(tokens));
	}
	
	public static String[] asStringArray (TokensList tl) {
		String[] s = new String[tl.size()];
		for ( int i = 0; i < tl.size(); i++ ) {
			s[i] = tl.get(i);
		}
		return s;
	}
	

	
	public int hashCode() {
		return super.hashCode();
	}

	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if ( ! ( obj instanceof TokensList ) ) {
			return false;
		}
		if ( this.size() != ((TokensList)obj).size() ) {
			return false;
		}
		for ( int i = 0; i < this.size(); i++ ) {
			String str1 = this.get(i);
			String str2 = ((TokensList)obj).get(i);
			if ( str1.compareTo(str2) != 0 ) {
				return false;
			}
		}
		return true;
	}
		
	// OTHER METHODS
	
	public Boolean contains (TokensList tl) {		
		return this.containsAll(tl);
	}
	
}