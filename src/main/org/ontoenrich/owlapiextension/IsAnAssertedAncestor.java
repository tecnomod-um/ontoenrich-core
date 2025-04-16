package org.ontoenrich.owlapiextension;

import java.util.HashSet;
import java.util.stream.Stream;

import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLClassExpression;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.search.EntitySearcher;

public class IsAnAssertedAncestor {

	   
    /**
     * Check if the input class soruceClass has ancestor the class ascentorClass as an ancestor. This method just considers asserted classes, not inferred.
     * 
     * @param owlOntology Ontology where the classes are
     * @param sourceClass Class that must to be the descendant
     * @param ancestorClass Class that must to be the ancestor
     * 
     * @return If sourceClass is a descendant of ancestorClass
     */
    public static boolean execute (OWLOntology owlOntology, OWLClass sourceClass, OWLClass ancestorClass) {
    	// Initialize the set of the search...
    	HashSet<OWLClass> closeNodesSet = new HashSet<OWLClass>();
    	HashSet<OWLClass> openNodesSet  = new HashSet<OWLClass>();    	
    	// Set sourceClass as an close node...
    	closeNodesSet.add(sourceClass);
    	return isAnAncestor_Rec(closeNodesSet, openNodesSet, owlOntology, ancestorClass);
    }
    
    /**
     * Recursive algorithm of the method isAnAncestor. This algorithm covers all the paths in a graph starting from the sourceClass node and return if any of the nodes in the paths are the ancestorClass. 
     * 
     * @param closeNodeSet Set that contain nodes to expand in the algorithm
     * @param openNodesSet Set with the expanded nodes, that avoid to follow infinite paths 
     * @param owlOntology Ontology where the classes are
     * @param ancestorClass that must to be the ancestor
     * 
     * @return If any of the nodes in closeNodesSet is a descendant of ancestorClass
     */
    private static boolean isAnAncestor_Rec (HashSet<OWLClass> closeNodesSet, HashSet<OWLClass> openNodesSet, OWLOntology owlOntology, OWLClass ancestorClass) {

        // BASE CASE: if the set of close nodes is empty the algorithm finishes
        if ( closeNodesSet.isEmpty() ) return false;
        
        // RECURSIVE CASE: continue the search expanding a close node if it was not expended previously
        OWLClass owlCurrentNode = closeNodesSet.iterator().next();
        closeNodesSet.remove(owlCurrentNode);
        if ( openNodesSet.contains(owlCurrentNode) ) {
            return isAnAncestor_Rec(closeNodesSet, openNodesSet, owlOntology, ancestorClass);
        }
        // Register current node as opened
        openNodesSet.add(owlCurrentNode);
        if ( ancestorClass.getIRI().toURI().toString().compareTo(owlCurrentNode.getIRI().toURI().toString()) == 0 ) { return true; } 
        
        // We expand the node, adding ancestors to the set of nodes to expand...
		// OWL API 4.0.2
        Stream<OWLClassExpression> listaExtensiones = EntitySearcher.getSuperClasses(owlCurrentNode, owlOntology);
        // OWL API 3.4.3
        //Collection<OWLClassExpression> listaExtensiones = owlCurrentNode.getSuperClasses(owlOntology);
        
        closeNodesSet.addAll(ReduceSetOfClassesToAssertedClasses.execute(listaExtensiones));
        return isAnAncestor_Rec(closeNodesSet, openNodesSet, owlOntology, ancestorClass);
        
    }
	
}
