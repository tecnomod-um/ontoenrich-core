package org.ontoenrich.owlapiextension;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import org.ontoenrich.issues.Issue;
import org.ontoenrich.issues.IssueMultipleLabels;
import org.semanticweb.owlapi.model.OWLAnnotation;
import org.semanticweb.owlapi.model.OWLAnnotationProperty;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLLiteral;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.search.EntitySearcher;
import org.semanticweb.owlapi.vocab.OWLRDFVocabulary;

public class GetRDFLabel {

    public static String execute ( OWLOntology owlOntology, OWLClass sourceClass, List<Issue> issues ) {

    	OWLAnnotationProperty annotationProperty = owlOntology.getOWLOntologyManager().getOWLDataFactory().getOWLAnnotationProperty(OWLRDFVocabulary.RDFS_LABEL.getIRI());
		Collection<OWLAnnotation> rdfLabels = EntitySearcher.getAnnotations(sourceClass, owlOntology, annotationProperty).collect(Collectors.toList());
		if ( rdfLabels.size() > 1 ) {

			String msg = "The class <"+sourceClass.getIRI().toURI().toString()+"> has more of one RDF Label.";
			
			// Return the largest one
			Iterator<OWLAnnotation> it = rdfLabels.iterator();
			String largestLiteral = null; 
			while ( it.hasNext()) {
				OWLAnnotation anotation = it.next();
				String literal = ((OWLLiteral) anotation.getValue()).getLiteral();
				if ( largestLiteral == null ) {
					largestLiteral = literal;
				}
				if ( literal.length() > largestLiteral.length() ) {
					largestLiteral = literal;
				}
			}
			
			// Register this as an issue
			msg += " In the lexical analysis, the largest one was processed ("+largestLiteral+").";
			issues.add(new IssueMultipleLabels(sourceClass, rdfLabels.size(), msg));
			
			return largestLiteral;
			
		}
		if ( rdfLabels.isEmpty()) {
			return null;
		}
		else {
			OWLAnnotation anotation = rdfLabels.iterator().next();
			return ((OWLLiteral) anotation.getValue()).getLiteral();
		}
    }
	
}
