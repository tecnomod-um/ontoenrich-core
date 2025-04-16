package org.ontoenrich.owlapiextension;

import java.util.HashSet;
import java.util.Iterator;

import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.search.EntitySearcher;

public class GetAssertedNodesUntilThing {

	/**
     * Return a set with all the asserted classes that are in the path from sourceClass (including this class into results) to the Thing node navigating through the ancestors. 
     * 
     * @param owlOntology Ontology where the classes are
     * @param sourceClass Initial class from the path until Thing starts
     * 
     * @return A set with all the asserted classes from sourceClass to Thing node
     */
    public static HashSet<OWLClass> execute ( OWLOntology owlOntology, OWLClass sourceClass ) {
        
    	// Define the object with the set of nodes until the Thing node
    	HashSet<OWLClass> nodesUntilThing = new HashSet<OWLClass>();
        
        // Create a set of nodes to expand...
    	HashSet<OWLClass> nodesToExpand = new HashSet<OWLClass>();
    	nodesToExpand.add(sourceClass);
    	
    	// Cover all the nodes ancestor of the source nodes until arrives to the Thing
    	while ( ! nodesToExpand.isEmpty() ) {
    		Iterator<OWLClass> it = nodesToExpand.iterator();
    		OWLClass currentNode = it.next();
    		it.remove();
    		if ( IsAnAssertedClass.execute(currentNode) ) {
    			nodesUntilThing.add(currentNode);    			
    			// Expansion of the node obtaining the ancestors...
    			// OWL API 4.0.2
    			nodesToExpand.addAll(ReduceSetOfClassesToAssertedClasses.execute(EntitySearcher.getSuperClasses(currentNode, owlOntology)));
    			// OWL API 3.4.3
    			//nodesToExpand.addAll(reduceSetOfClassesToAssertedClasses(currentNode.getSuperClasses(owlOntology)));
    		}    		
    	}
    	
        return nodesUntilThing;
    
    }
	
}
