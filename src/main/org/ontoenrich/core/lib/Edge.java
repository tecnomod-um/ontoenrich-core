package org.ontoenrich.core.lib;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import org.ontoenrich.core.LexicalEnvironment;

/**
 * Represent an edge between two nodes of the graph model. The features that 
 * defined an edge are: source node, destination node and labels where the edge
 * belong registering the indexes where it appears (be aware because the same
 * edge could be more than one in the same label).
 *
 */
public class Edge {
    
    /** Both nodes that make up an edge (an edge is directed) */
    public Node sourceNode;
    public Node destinationNode;

    /** Map indexes by idLabels where an edge appears and indexes within the label where it is part of */
    protected HashMap<String, SetOfIndex> indexesByIdLabels;

    protected Edge( LexicalEnvironment infoEnviroment, Node sourceNode, Node destinationNode) {

        // Preconditions.
        if (sourceNode == null) { throw new IllegalArgumentException("Bean_Edge.msgExcepcionParamNodoOrigen"); }
        if (destinationNode == null) { throw new IllegalArgumentException("Bean_Edge.msgExcepcionParamNodoDestino"); }

        // Set or create attributes of this class.
        this.sourceNode = sourceNode;
        this.destinationNode = destinationNode;
        this.indexesByIdLabels = new HashMap<String, SetOfIndex>();
        
    }
    
    /**
     * Add to an edge a new label and the index where it appears.
     * 
     */
    protected final void addFrase(String idLabel, int indexEdgeInLabel) {

        if ( ! indexesByIdLabels.containsKey(idLabel) ) { indexesByIdLabels.put(idLabel, new SetOfIndex()); }

        indexesByIdLabels.get(idLabel).add(indexEdgeInLabel);
        
    }

    /**
     * Return all labels where current edge appears in a concrete index.
     * 
     */
    public Set<String> getLabelsFilteringByIndex (Integer filteringIndex) {
        
        HashSet<String> result = new HashSet<String>();
        
        for ( String idSentence : this.indexesByIdLabels.keySet() ) {
            if ( this.indexesByIdLabels.get(idSentence).contains(filteringIndex) ) { result.add(idSentence); }          
        }
        
        return result;
    }
    
    public Set<String> getLabels () {
        
        HashSet<String> result = new HashSet<String>();
        
        for ( String idSentence : this.indexesByIdLabels.keySet() ) {
            result.add(idSentence);          
        }
        
        return result;
    }
    
}
