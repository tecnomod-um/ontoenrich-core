package org.ontoenrich.cmd;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Paths;

import org.junit.Test;
import org.ontoenrich.config.TypeOfDelimiterStrategy;
import org.ontoenrich.config.TypeOfFilters;
import org.ontoenrich.config.TypeOfTargetEntity;
import org.ontoenrich.core.metrics.locality.LrLocalityMetric_Result;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;

public class Test_LR_Metric_Locality {
	
	@Test
	public void calculate_LexicalAnalysis_CmdHelp()
			throws OWLOntologyCreationException, FileNotFoundException, IOException, Exception {

		// Check help
		String[] args = new String[] { "--help" };
		OntoEnrich.main(args);

	}

	@Test
	public void calculate_ModularityMetric_ToRdf()
			throws OWLOntologyCreationException, FileNotFoundException, IOException, Exception {

		// Generate the output file
		File outputRdfFile = File.createTempFile("la_", ".rdf");
		outputRdfFile.delete();

		// Create the parameters
		String[] args = new String[] { "--ontology-path-or-url",
				Paths.get(Test_LexicalAnalysis.resourcePath, "SCTJULY20_label_modified_module.owl").toString(), "--type-of-target-entity",
				TypeOfTargetEntity.CLASS_RDF_LABELS.toString(), "--case-sensitive", "false",
				"--type-of-delimiter-strategy", TypeOfDelimiterStrategy.CHARACTER_TOKENS_DELIMITER_LIST.toString(),
				"--character-delimiter-list", "\" ;_;-;/;,\"", "--minimum-coverage-threshold", String.valueOf(5),
				"--type-of-filters-list", TypeOfFilters.REMOVE_LRS_THAT_ARE_NOT_LABELS.toString(), "--calculate-metric-locality", 
				"true", "--rdf-output-file", outputRdfFile.getPath() , "--include-obsolete-entities",
				"false"};
		
		for (String arg : args) {
			System.out.print(arg+" ");
		}

		OntoEnrich.main(args);

		// Copy the objects in the variables
		for ( LrLocalityMetric_Result lrsLocs : OntoEnrich.lrsLocalities ) {
			System.out.println(lrsLocs.toString());
			System.out.println();
		}

		// Shoy output
		System.out.println("RDF generated in file: " + outputRdfFile.getPath());

	}

}
