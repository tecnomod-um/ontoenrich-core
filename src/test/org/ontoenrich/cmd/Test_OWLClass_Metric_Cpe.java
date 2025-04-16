package org.ontoenrich.cmd;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Arrays;

import org.apache.jena.shared.NamespaceEndsWithNameCharException;
import org.junit.Test;
import org.ontoenrich.config.TypeOfDelimiterStrategy;
import org.ontoenrich.config.TypeOfFilters;
import org.ontoenrich.config.TypeOfTargetEntity;
import org.ontoenrich.core.LexicalEnvironment;
import org.ontoenrich.core.metrics.cpe.OWLClassCpeMetric_Result;
import org.ontoenrich.core.metrics.cpe.OWLOntologyCpeMetric;
import org.ontoenrich.core.metrics.cpe.OWLOntologyCpeMetric_Result;
import org.ontoenrich.core.metrics.modularity.LrModularityMetric_Result;
import org.ontoenrich.export.rdf.ontologyAnalysis.OWLClass_CPE_Metric_RDFWrapper;
import org.ontoenrich.export.rdf.ontologyAnalysis.OWLOntology_CPE_Metric_RDFWrapper;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;

import es.um.dis.tecnomod.oquo.utils.Namespaces;

public class Test_OWLClass_Metric_Cpe {
	
	private static final String resourcePath = Paths.get("", "src", "test", "org", "cmd").toAbsolutePath().toString();

	private LexicalEnvironment le1 = null;
	private LexicalEnvironment le2 = null;
	
	private OWLOntologyCpeMetric_Result intradecompositions = null;
	private OWLOntologyCpeMetric_Result extradecompositions = null;
	
	@Test
	public void test_CPE_intradecomposition_ToRDF() throws OWLOntologyCreationException, FileNotFoundException, IOException, Exception {

		// Generate the output file
		File outputRdfFile = File.createTempFile("la_", ".rdf");
		outputRdfFile.delete();

		// Create the parameters
		String[] args = new String[] { "--ontology-path-or-url",
				Paths.get(Test_LexicalAnalysis.resourcePath, "SCTJULY20_label_modified_module.owl").toString(), "--type-of-target-entity",
				TypeOfTargetEntity.CLASS_RDF_LABELS.toString(), "--case-sensitive", "false",
				"--type-of-delimiter-strategy", TypeOfDelimiterStrategy.CHARACTER_TOKENS_DELIMITER_LIST.toString(),
				"--character-delimiter-list", "\" ;_;-;/;,\"", "--minimum-coverage-threshold", String.valueOf(5),
				"--type-of-filters-list", TypeOfFilters.REMOVE_LRS_THAT_ARE_NOT_LABELS.toString(), 
				"--calculate-metric-cpe-intradecompositions", "true",
				"--rdf-output-file", outputRdfFile.getPath(), "--include-obsolete-entities", "false"};
				
		for (String arg : args) {
			System.out.print(arg+" ");
		}

		OntoEnrich.main(args);

		// Copy the objects in the variables
		for ( OWLClassCpeMetric_Result owlClassCPE : OntoEnrich.owlClassCPEs_intra ) {
			//if ( owlClassCPE.getValue() != 0) {
				System.out.println(owlClassCPE.toString(owlClassCPE.getLeSource(), owlClassCPE.getLeTarget()));
				System.out.println();
			//}		
		}

		// Shoy output
		System.out.println("RDF generated in file: " + outputRdfFile.getPath());
	}
	
	@Test
	public void test_CPE_extradecomposition_ToRDF() throws OWLOntologyCreationException, FileNotFoundException, IOException, Exception {

		// Generate the output file
		File outputRdfFile = File.createTempFile("la_", ".rdf");
		outputRdfFile.delete();

		// Create the parameters
		String[] args = new String[] { "--ontology-path-or-url",
				Paths.get(Test_LexicalAnalysis.resourcePath, "SCTJULY20_label_modified_module.owl").toString(), "--type-of-target-entity",
				TypeOfTargetEntity.CLASS_RDF_LABELS.toString(), "--case-sensitive", "false",
				"--type-of-delimiter-strategy", TypeOfDelimiterStrategy.CHARACTER_TOKENS_DELIMITER_LIST.toString(),
				"--character-delimiter-list", "\" ;_;-;/;,\"", "--minimum-coverage-threshold", String.valueOf(5),
				"--type-of-filters-list", TypeOfFilters.REMOVE_LRS_THAT_ARE_NOT_LABELS.toString(), 
				"--calculate-metric-cpe-extradecompositions", "true",
				"--calculate-metric-cpe-extradecompositions-ontologies-of-interest", "http://purl.obolibrary.org/obo/ro.owl,http://purl.obolibrary.org/obo/bfo.owl",
				"--rdf-output-file", outputRdfFile.getPath(), "--include-obsolete-entities", "false"};
				
		for (String arg : args) {
			System.out.print(arg+" ");
		}

		OntoEnrich.main(args);

		// Copy the objects in the variables
		for ( OWLClassCpeMetric_Result owlClassCPE : OntoEnrich.owlClassCPEs_extra ) {
			//if ( owlClassCPE.getValue() != 0) {
				System.out.println(owlClassCPE.toString(owlClassCPE.getLeSource(), owlClassCPE.getLeTarget()));
				System.out.println();
			//}	
		}

		// Shoy output
		System.out.println("RDF generated in file: " + outputRdfFile.getPath());
	}
	
}
