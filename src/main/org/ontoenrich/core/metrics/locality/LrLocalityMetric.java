package org.ontoenrich.core.metrics.locality;

import java.util.HashSet;

import org.apache.commons.text.similarity.LevenshteinDistance;
import org.ontoenrich.core.Label;
import org.ontoenrich.core.LexicalRegularity;
import org.ontoenrich.owlapiextension.GetAssertedNodesUntilThing;
import org.ontoenrich.owlapiextension.GetOWLClass;
import org.ontoenrich.owlapiextension.GetRDFLabel;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLOntology;

public class LrLocalityMetric {

	private OWLOntology owlOntology;
	private Double conceptHierarchicalProximity;
	private Double conceptPropertiesSimilarity;
	private Double conceptNamingSimilarity;
		
	/** 
	 * Calculate de Locality Metric of a class
	 * 
	 * @param owlOntology Ontology that contains the concepts
	 * @param conceptHierarchicalProximity Double value that symbolizes the weight of the concept hierarchical proximity
	 * @param conceptPropertiesSimilarity Double value that symbolizes the weight of the concept properties similarity
	 * @param conceptNamingSimilarity Double value that symbolizes the weight of the concept naming similarity
	 */
	public LrLocalityMetric (OWLOntology owlOntology, 
			Double conceptHierarchicalProximity, 
			Double conceptPropertiesSimilarity, 
			Double conceptNamingSimilarity ) {
		this.owlOntology = owlOntology;
		this.conceptHierarchicalProximity = conceptHierarchicalProximity;
		this.conceptPropertiesSimilarity = conceptPropertiesSimilarity;
		this.conceptNamingSimilarity = conceptNamingSimilarity;
	}
	
	public LrLocalityMetric_Result calculateMetric(LexicalRegularity lr) throws Exception {
		return getLocalityMeasure(lr);
	}
	
	public LrLocalityMetric_Result getLocalityMeasure(LexicalRegularity lr) {

		// First we create a distance matrix that will contain all the pairs in the 
		// Cartesian product {ClassesWhereTheLPAppear}x{ClassesWhereTheLPAppear}
		LrLocalityDistanceMatrix distanceMatrix = new LrLocalityDistanceMatrix(lr.getStrPattern());
		
		// Obtain the whole set of labels where the lexical pattern appears
		Object[] labelsArray = lr.getIdLabelsWhereItAppears().toArray();
		
		// We build the distance between each pair in the Cartesian using the distance
		// function specified in distFuncSpecs input parameter.
		for (int i = 1; i < labelsArray.length; i++) {
            for (int j = 0; j < labelsArray.length; j++) {
            	
            	// We filter as the matrix is symmetric matrix
            	if ( (j != i) && (j<i) ) { 
            		// Extraction of current pair of classes
                    String strClassEjeX = ((Label) labelsArray[i]).getIdLabel();
                    String strClassEjeY = ((Label) labelsArray[j]).getIdLabel();
                    OWLClass owlClassEjeX = GetOWLClass.execute(owlOntology, ((Label) labelsArray[i]).getIdLabel(), false);
                    OWLClass owlClassEjeY = GetOWLClass.execute(owlOntology, ((Label) labelsArray[j]).getIdLabel(), false);

                    // Calculation of the distance between them
                    Double distancia = getDistance(owlClassEjeX, owlClassEjeY);
                    
                    // Save the value in the matrix building a lower triangular matrix
                    if (i > j) {
                    	distanceMatrix.set(strClassEjeX, strClassEjeY, distancia);
                    }
                    if (j > i) {
                    	distanceMatrix.set(strClassEjeY, strClassEjeX, distancia);
                    }
            	}
            }
		}
				
		// Create the execution context
		String configExectionContext = "";
		configExectionContext += "conceptHierarchicalProximity: "+conceptHierarchicalProximity+"\n";
		configExectionContext += "conceptPropertiesSimilarity: "+conceptPropertiesSimilarity+"\n";
		configExectionContext += "conceptNamingSimilarity: "+conceptNamingSimilarity+"\n";
		
		// Return the object 
		return new LrLocalityMetric_Result(lr, distanceMatrix, configExectionContext);
		
	}
	
public Double getDistance(OWLClass owlClass1, OWLClass owlClass2) {
		
		return concept_similarity(owlClass1, owlClass2);		

	}
	
	/**
	 * Calculate the distance of two classes in the ontology. This metric take into account three factors: proximity of the concepts in the hierarchy, if the named of the concepts is similar (according to a Levensthein distance) and the properties of the concepts. The weight for each of these parameters is controled by the parameters cp1, cp2 and cp3. cp1+cp2+cp3 muest add 1. For instance, cp1=1, cp2=0 and cp3=0 will take into account the distribution in the hierarchy. cp1=0.33, cp2=0.33 and cp3=0.33 will consider all equally important. 
	 * 
	 * @param concept1 A class of the ontology
	 * @param concept2 A class of the ontology
	 * 
	 * @return Value between 0 and 1 indicating the proximity of two concepts
	 */
    private Double concept_similarity (OWLClass concept1, OWLClass concept2) {
        
        if ( (conceptHierarchicalProximity + conceptPropertiesSimilarity + conceptNamingSimilarity) != 1.0 ) {
            throw new IllegalArgumentException("The parameters cp1, cp2 and cp3 must sum 1.0");
        }
            
        // Calculate the functions if the weigth is different to 0...
        Double cp1Value = 0.0;
        if ( conceptHierarchicalProximity != 0 ) cp1Value = conceptHierarchicalProximity * concept_hierarchical_proximity(concept1, concept2);
        Double cp2Value = 0.0;
        if ( conceptPropertiesSimilarity != 0 ) cp2Value = conceptPropertiesSimilarity * concept_properties_similarity(concept1, concept2);
        Double cp3Value = 0.0;
        if ( conceptNamingSimilarity != 0 ) cp3Value = conceptNamingSimilarity * concept_naming_similarity_levensthein(concept1, concept2); 
        
        // Create the ponderation of single values...
        Double result =  cp1Value + cp2Value + cp3Value;
        
        return result;
                
    }
    
    /**
     * Return a value between 0 and 1 indicating how proximity between two concepts
     * 
     * @param owlOntology Ontology where the concepts appear
     * @param concept1 Concept 1
     * @param concept2 Concept 2
     * 
     * @return Value between 0 and 1. 0 means the same concept and 1 the opposite.
     */
    private Double concept_hierarchical_proximity(OWLClass concept1, OWLClass concept2) {
        
    	 // Create all the super elements until reach the Thing node
        HashSet<OWLClass> pathTilSuperClassConcept1 = GetAssertedNodesUntilThing.execute(owlOntology, concept1);
        pathTilSuperClassConcept1.remove(concept1);
        HashSet<OWLClass> pathTilSuperClassConcept2 = GetAssertedNodesUntilThing.execute(owlOntology, concept2);
        pathTilSuperClassConcept2.remove(concept2);
        
        // Get The number of ancestors until the Thing node
        Double superElement1 = Double.parseDouble(Integer.valueOf(pathTilSuperClassConcept1.size()+1).toString());
        Double superElement2 = Double.parseDouble(Integer.valueOf(pathTilSuperClassConcept2.size()+1).toString());
        
        // We calculate the intersection of the ancestors
        pathTilSuperClassConcept1.retainAll(pathTilSuperClassConcept2);
        Double intersection = Double.parseDouble(Integer.valueOf(pathTilSuperClassConcept1.size()).toString());
        
        // Calculate the distance metric
        Double union = (superElement1-intersection) + (superElement2-intersection) + intersection;
        Double distance = (union - intersection) / union;
        
        if (distance < 0) { return 0.0; }
        return 1 - distance;
        
    }

    /**
     * TODO FUNCTION NOT IMPLEMENTED YET
     * 
     * @param owlOntology
     * @param concept1
     * @param concept2
     * @return
     */
    private  Double concept_properties_similarity (OWLClass concept1, OWLClass concept2 ) {
    	throw new IllegalStateException("The function for measuring the concept_properties_similarity is not implemented.");
    }
    
    /**
     * Apply the Levensthein distance between the class labels. 
     * 
     * @param owlOntology Ontology where the concepts appear
     * 
     * @param concept1 Concept 1
     * @param concept2 Concept 2
     * 
     * @return Normalised Levensthein distance between two concepts (1 close, 0 far)
     */
    private Double concept_naming_similarity_levensthein ( OWLClass concept1, OWLClass concept2 ) {

    	String labelConcept1 = GetRDFLabel.execute(owlOntology, concept1, null);
    	String labelConcept2 = GetRDFLabel.execute(owlOntology, concept2, null);
    	
    	// Normalised the distance between 0 and 1
    	double levenshtein = LevenshteinDistance.getDefaultInstance().apply(labelConcept1, labelConcept2).doubleValue();
    	
    	// Calculate the distance normalised between 0 and 1
    	// Src: https://stackoverflow.com/questions/64113621/how-to-normalize-levenshtein-distance-between-0-to-1
        double levenshteinNormalised = 1.0-(levenshtein / Math.max(labelConcept1.length(), labelConcept2.length()));

        // Return the normalised value
        return levenshteinNormalised;

    }
	

}
