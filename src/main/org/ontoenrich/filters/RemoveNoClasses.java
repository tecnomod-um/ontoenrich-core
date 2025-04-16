package org.ontoenrich.filters;

import java.util.List;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterables;

import org.ontoenrich.core.LexicalRegularity;

public class RemoveNoClasses {

	public static void execute (List<LexicalRegularity> lrs) {
		
		Iterables.removeIf(lrs, new Predicate<LexicalRegularity>() {
		    @Override
		    public boolean apply(LexicalRegularity element) {
		      if( ! element.getIsAClass() ) {
		        return true;
		      }
		      return false;
		    }
		  }); 
		
	}
	
}
