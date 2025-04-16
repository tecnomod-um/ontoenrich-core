package org.ontoenrich.cmd;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.ontoenrich.config.TypeOfDelimiterStrategy;
import org.ontoenrich.config.TypeOfFilters;
import org.ontoenrich.config.TypeOfTargetEntity;
import org.ontoenrich.core.LexicalEnvironment;
import org.ontoenrich.core.LexicalRegularity;
import org.ontoenrich.core.metrics.cpe.OWLClassCpeMetric_Result;
import org.ontoenrich.core.metrics.cpe.OWLOntologyCpeMetric;
import org.ontoenrich.core.metrics.cpe.OWLOntologyCpeMetric_Result;
import org.ontoenrich.core.metrics.locality.LrLocalityMetric;
import org.ontoenrich.core.metrics.locality.LrLocalityMetric_Result;
import org.ontoenrich.core.metrics.modularity.LrModularityMetric;
import org.ontoenrich.core.metrics.modularity.LrModularityMetric_Result;
import org.ontoenrich.export.rdf.lexicalAnalysis.LA_Issue_MultipleRDFLabels_RDFWrapper;
import org.ontoenrich.export.rdf.lexicalAnalysis.LA_RDFWrapper;
import org.ontoenrich.export.rdf.lexicalAnalysis.LR_Metric_Locality_RDFWrapper;
import org.ontoenrich.export.rdf.lexicalAnalysis.LR_Metric_Modularity_RDFWrapper;
import org.ontoenrich.export.rdf.lexicalAnalysis.OwlClass_Metric_CPE_RDFWrapper;
import org.ontoenrich.filters.RemoveNoClasses;
import org.ontoenrich.issues.Issue;
import org.ontoenrich.issues.IssueMultipleLabels;
import org.ontoenrich.owlapiextension.GetOWLClass;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLOntologyCreationException;

import es.um.dis.tecnomod.oquo.utils.Namespaces;


public class OntoEnrich {
	
	public static LexicalEnvironment le = null;
	public static LinkedList<LexicalRegularity> lrs = null;
	public static LinkedList<LrLocalityMetric_Result> lrsLocalities = null;
	public static LinkedList<LrModularityMetric_Result> lrsModularities = null;
	public static LinkedList<OWLClassCpeMetric_Result> owlClassCPEs_intra = null;
	public static LinkedList<OWLClassCpeMetric_Result> owlClassCPEs_extra = null;

	public static void main(String[] args) throws OWLOntologyCreationException, FileNotFoundException, IOException, Exception {
		
		// create the Options
		Options options = new Options();

		// HELP
		Option opt = new Option("h", "help", false, "Show help.");
		opt.setRequired(false);
		options.addOption(opt);
		
		// BASIC Lexical Analysis
		opt = new Option(null, "ontology-path-or-url", true, "The file path or URL with the ontology.");
		opt.setRequired(true);
		options.addOption(opt);
		
		opt = new Option(null, "type-of-target-entity", true, "Type of target entity used to detect the LRs. Values: "+String.join(" ", EnumSet.allOf(TypeOfTargetEntity.class).stream().map(Enum::name).toArray(String[]::new)));
		opt.setRequired(true);
		options.addOption(opt);
		
		opt = new Option(null, "case-sensitive", true, "If LRs are case sensitive of not. Values: true or false");
		opt.setRequired(true);
		options.addOption(opt);
		
		opt = new Option(null, "type-of-delimiter-strategy", true, "Type of delimiter strategy to calculate tokens. Values: "+String.join(" ", EnumSet.allOf(TypeOfDelimiterStrategy.class).stream().map(Enum::name).toArray(String[]::new)));
		opt.setRequired(true);
		options.addOption(opt);
		
		opt = new Option(null, "character-delimiter-list", true, "List of deliminters between \\\" and separated  by semi-colon.");
		opt.setRequired(false);
		options.addOption(opt);
		
		opt = new Option(null, "minimum-coverage-threshold", true, "Minumum number of labels where a LR must appear. Values: integers");
		opt.setRequired(true);
		options.addOption(opt);
		
		opt = new Option(null, "type-of-filters-list", true, "List of filters to be apply in the Lexical Analysis. Values separated by comma of: "+String.join(" ", EnumSet.allOf(TypeOfFilters.class).stream().map(Enum::name).toArray(String[]::new)));
		opt.setRequired(false);
		options.addOption(opt);
		
		opt = new Option(null, "include-obsolete-entities", true, "If obsolete entities (classes) are included in the analysis. Values: true or false");
		opt.setRequired(false);
		options.addOption(opt);
		
		opt = new Option(null, "calculate-metric-locality", true, "If the locality of LRs must be calculated. Values: true or false");
		opt.setRequired(false);
		options.addOption(opt);
		
		opt = new Option(null, "calculate-metric-modularity", true, "If the modularity of LRs must be calculated. Values: true or false");
		opt.setRequired(false);
		options.addOption(opt);
		
		opt = new Option(null, "calculate-metric-modularity-classes-of-interest", true, "List of URIs of the classes of interes to calculate the modularity metric. Values separated by comma.");
		opt.setRequired(false);
		options.addOption(opt);
		
		opt = new Option(null, "calculate-metric-cpe-intradecompositions", true, "If the CPE intra must be calculated. Values: true or false");
		opt.setRequired(false);
		options.addOption(opt);

		opt = new Option(null, "calculate-metric-cpe-extradecompositions", true, "If the CPE extra must be calculated. Values: true or false");
		opt.setRequired(false);
		options.addOption(opt);

		opt = new Option(null, "calculate-metric-cpe-extradecompositions-ontologies-of-interest", true, "List of URIs of the ontologies of interes to calculate the modularity metric. Values separated by comma.");
		opt.setRequired(false);
		options.addOption(opt);
		
		
		opt = new Option(null, "rdf-output-file", true, "File path where the RDF with the results are generated. Value: local file path.");
		opt.setRequired(true);
		options.addOption(opt);
		
		for (String arg : args) {
            if ( ( arg != null ) && ( arg.equals("-h") || arg.equals("--help") ) ) {
                // Mostrar ayuda y salir
                HelpFormatter formatter = new HelpFormatter();
                formatter.printHelp("CLITest", options);
                return;  
            }
        }
		
		// create the command line parser
		CommandLineParser parser = new DefaultParser();
		
		try {

		    // parse the command line arguments
		    CommandLine line = parser.parse(options, args);
		    
		    // STEP 1: perform a lexical analysis
		    String owlOntologyFileOrUrl = line.getOptionValue("ontology-path-or-url");
			TypeOfTargetEntity typeOfTargetEntity = TypeOfTargetEntity.valueOf(line.getOptionValue("type-of-target-entity"));
			Boolean caseSensitive = Boolean.parseBoolean(line.getOptionValue("case-sensitive"));
			TypeOfDelimiterStrategy typeOfDelimiterStrategy = TypeOfDelimiterStrategy.valueOf(line.getOptionValue("type-of-delimiter-strategy"));
			List<Character> characterDelimiterList = null;
			if ( typeOfDelimiterStrategy == TypeOfDelimiterStrategy.CHARACTER_TOKENS_DELIMITER_LIST) {
				String[] delimiters = line.getOptionValue("character-delimiter-list").split(";");
				characterDelimiterList = new ArrayList<Character>();
				for ( String delimiter : delimiters ) {
					if ( delimiter.toCharArray().length != 1) {
						throw new IllegalArgumentException("The character-delimiter-list is invalid. Check help.");
					}
					characterDelimiterList.add(delimiter.toCharArray()[0]);
				}
			}
			Integer minimumCoverageThreshold = Integer.parseInt(line.getOptionValue("minimum-coverage-threshold"));
			String[] typeOfFiltersList = line.getOptionValue("type-of-filters-list").split(",");
			List<TypeOfFilters> filters = new ArrayList<TypeOfFilters>();
			for ( String typeOfFilterStr : typeOfFiltersList ) {
				filters.add(TypeOfFilters.valueOf(typeOfFilterStr));
			}
			Boolean includeObsoleteEntities = Boolean.parseBoolean(line.getOptionValue("include-obsolete-entities"));
			
			calculate_LexicalAnalysis(
					owlOntologyFileOrUrl,
					typeOfTargetEntity,
					caseSensitive,
					typeOfDelimiterStrategy,
					characterDelimiterList,
					minimumCoverageThreshold,
					filters,
					includeObsoleteEntities);
			
			// STEP 2: caculate metrics
			
			
		    // STEP 2.1. CALCULATE LOCALITY

		    Boolean calculateMetricLocality = Boolean.parseBoolean(line.getOptionValue("calculate-metric-locality"));
		    
		    if ( calculateMetricLocality ) {
				// Calculate the Locality metric of the LRs
				lrsLocalities = new LinkedList<LrLocalityMetric_Result>();
				for ( LexicalRegularity lr : lrs ) {
					LrLocalityMetric metric = new LrLocalityMetric(le.owlApiOntology, 
							1.0 /*conceptHierarchicalProximity*/, 
							0.0 /*conceptPropertiesSimilarity*/, 
							0.0 /*conceptNamingSimilarity*/);
					LrLocalityMetric_Result metricResult = metric.calculateMetric(lr);
					lrsLocalities.add(metricResult);
					//System.out.println(lr.getStrPattern()+": "+metricResult.getValue());
				}		    	
		    }

		    // STEP 2.2. CALCULATE MODULARITY
		    
		    Boolean calculateMetricModularity = Boolean.parseBoolean(line.getOptionValue("calculate-metric-modularity"));

		    if ( calculateMetricModularity ) {
				
		    	if ( line.getOptionValue("calculate-metric-modularity-classes-of-interest") == null ) {
		    		throw new IllegalArgumentException("If calculate-metric-modularity is true, the parameter calculate-metric-modularity-classes-of-interest is compulsory.");
		    	}

		    	// Create the classes of interest
		    	String[] classesOfInterestStr = line.getOptionValue("calculate-metric-modularity-classes-of-interest").split(",");
				Set<OWLClass> targetClasses = new HashSet<OWLClass>();
				for ( String classOfInterestStr : classesOfInterestStr ) {
					if ( ! classOfInterestStr.trim().isEmpty()) {
						targetClasses.add(GetOWLClass.execute(le.owlApiOntology, classOfInterestStr, true));		
					}
				}
				if ( targetClasses.isEmpty() ) {
		    		throw new IllegalArgumentException("If calculate-metric-modularity is true, the parameter calculate-metric-modularity-classes-of-interest can not be empty.");
		    	}


				// Calculate the Modularity metric of the LRs
				lrsModularities = new LinkedList<LrModularityMetric_Result>();
				LrModularityMetric metric = new LrModularityMetric(le.owlApiOntology, targetClasses); 		
				for ( LexicalRegularity lr : lrs ) {
					LrModularityMetric_Result metricResult = metric.calculateMetric(lr);
					lrsModularities.add(metricResult);
					//System.out.println(metricResult.getModularDistribution());
				}
				
		    }
		    
		    // STEP 2.3. CALCULATE CPE - intra
		    
		    Boolean calculateMetricCpeIntra = Boolean.parseBoolean(line.getOptionValue("calculate-metric-cpe-intradecompositions"));

		    if ( calculateMetricCpeIntra ) {
				
		    	owlClassCPEs_intra = new LinkedList<OWLClassCpeMetric_Result>();
		    	
		    	// STEP 2.3.1: create the object and calculate de Decomposition
		    	
		    	String context = "typeOfCPE: intradecomposition"+"\n";
				OWLOntologyCpeMetric cpeMetric = new OWLOntologyCpeMetric(context, le, le);
				OWLOntologyCpeMetric_Result intradecompositions = cpeMetric.calculateMetric();
				
				// STEP 3: register metric for each class
				for ( OWLClassCpeMetric_Result owlClassMetric : intradecompositions.getMetricsByClasses() ) {
					if (  owlClassMetric != null ) {
						owlClassCPEs_intra.add(owlClassMetric);
					}	
				}
				
		    }
		    
		    // STEP 2.4. CALCULATE CPE - extra
		    
		    Boolean calculateMetricCpeExtra = Boolean.parseBoolean(line.getOptionValue("calculate-metric-cpe-extradecompositions"));

		    if ( calculateMetricCpeExtra ) {
				
		    	if ( line.getOptionValue("calculate-metric-cpe-extradecompositions-ontologies-of-interest") == null ) {
		    		throw new IllegalArgumentException("If calculate-metric-cpe-extradecompositions is true, the parameter calculate-metric-cpe-extradecompositions-ontologies-of-interest is compulsory.");
		    	}

		    	owlClassCPEs_extra = new LinkedList<OWLClassCpeMetric_Result>();
		    	
		    	// Process the ontologies of interest
		    	String[] ontologiesOfInterestStr = line.getOptionValue("calculate-metric-cpe-extradecompositions-ontologies-of-interest").split(",");
				Set<String> targetOntologies = new HashSet<String>();
				for ( String targetOntologyStr : ontologiesOfInterestStr ) {
					if ( ! targetOntologyStr.trim().isEmpty()) {
						targetOntologies.add(targetOntologyStr);	
					}
				}
				if ( targetOntologies.isEmpty() ) {
		    		throw new IllegalArgumentException("If calculate-metric-cpe-extradecompositions is true, the parameter calculate-metric-cpe-extradecompositions-ontologies-of-interest is compulsory.");
		    	}
				
				// Calculate the metrics
				for ( String targetOntology : targetOntologies ) {
					
					// STEP 2.3.1: create the object and calculate the Decomposition
			    	
			    	String context = "typeOfCPE: extradecomposition, ontologyOfInterest: "+targetOntology+"\n";
			    	
			    	// Create the Lexical Environment of the ontologyOfInterest
			    	
					LexicalEnvironment targetOntologyLe = new LexicalEnvironment(
							le.getTypeOfTargetEntity(), 
							le.getCaseSensitive(), 
							le.getDelimiterStrategy(),
							le.getTokenDelimiters(),
							targetOntology,
							le.getDiscardedStopwordsNodes(),
							le.getIncludeObsoleteEntities());
			    	
			    	// Calculate the decompositions
					OWLOntologyCpeMetric cpeMetric = new OWLOntologyCpeMetric(context, le, targetOntologyLe);
					OWLOntologyCpeMetric_Result extraDecompositions = cpeMetric.calculateMetric();
					
					// STEP 3: show metric for each class
					for ( OWLClassCpeMetric_Result owlClassMetric : extraDecompositions.getMetricsByClasses() ) {
						if ( owlClassMetric != null ) {
							owlClassCPEs_extra.add(owlClassMetric);
						}	
					}
					
				}
				
		    }

			// STEP 3: save to RDF
			
			File rdfOutputFile = new File(line.getOptionValue("rdf-output-file"));
			
			// Create the wrapper
			LA_RDFWrapper laRDFWrapper = new LA_RDFWrapper(le, lrs);
			
			// Register issues
			for ( Issue issue : le.issues ) {
				if ( issue instanceof IssueMultipleLabels ) {
					LA_Issue_MultipleRDFLabels_RDFWrapper.registerIssue(laRDFWrapper, le.owlApiOntology, (IssueMultipleLabels) issue);
				}		
			}
			
			// Register the metrics in the model
			if ( lrsLocalities != null ) {
				for ( LrLocalityMetric_Result lrLocality : lrsLocalities) {
					LR_Metric_Locality_RDFWrapper.registerMetricResult(laRDFWrapper, lrLocality);
				}
			}
			if ( lrsModularities != null  ) {
				for ( LrModularityMetric_Result lrModularity : lrsModularities) {
					LR_Metric_Modularity_RDFWrapper.registerMetricResult(laRDFWrapper, lrModularity);
				}
			}
			if ( owlClassCPEs_intra != null  ) {
				for ( OWLClassCpeMetric_Result owlClassCpe : owlClassCPEs_intra) {
					OwlClass_Metric_CPE_RDFWrapper.registerMetricResult(laRDFWrapper, le, owlClassCpe);
				}
			}
			if ( owlClassCPEs_extra != null  ) {
				for ( OWLClassCpeMetric_Result owlClassCpe : owlClassCPEs_extra) {
					if ( owlClassCpe != null ) {
						OwlClass_Metric_CPE_RDFWrapper.registerMetricResult(laRDFWrapper, le, owlClassCpe);
					}
				}
			}
			
			
			// Set prefixes
			laRDFWrapper.getModel().setNsPrefixes(Namespaces.getPrefixMap());

			// Store in a file
			FileOutputStream fos = new FileOutputStream(rdfOutputFile);
			// laRDFWrapper.getModel().write(System.out, "NTRIPLES");
			laRDFWrapper.getModel().write(fos, "ttl");
		    
		}
		catch (ParseException e) {
            System.err.println("Error: " + e.getMessage());
		}

	}
	
	public static void calculate_LexicalAnalysis(
				String owlOntologyFileOrUrl,
				TypeOfTargetEntity typeOfTargetEntity,
				Boolean caseSensitive,
				TypeOfDelimiterStrategy typeOfDelimiterStrategy,
				List<Character> characterDelimiterList,
				Integer minimumCoverageThreshold,
				List<TypeOfFilters> filters,
				Boolean includeObsoleteEntities 
			) throws OWLOntologyCreationException, FileNotFoundException, IOException, Exception {
		
		// STEP 1: create the lexical environment
		le = new LexicalEnvironment(
				typeOfTargetEntity, 
				caseSensitive,
				typeOfDelimiterStrategy, 
				characterDelimiterList,
				owlOntologyFileOrUrl,
				null /* discardedStopwordsNodes */,
				includeObsoleteEntities);

		// STEP 2: drive lexical analysis.
		lrs = le.searchAllPatterns(minimumCoverageThreshold /* Minimum Coverage (in labels) */);
		System.out.println("Encontradas " + lrs.size() + " LRs");

		// STEP 3: apply filter
		for ( TypeOfFilters filter : filters ) {
			if (filter == TypeOfFilters.REMOVE_LRS_THAT_ARE_NOT_LABELS) {
				RemoveNoClasses.execute(lrs);
				System.out.println("Tras filtrar a aquellas LRs que son clases: " + lrs.size() + " LRs");		
			}
		}
	
		// STEP 4: expand LRs to not consecutive tokens
		/*for (LexicalRegularity lr : lrs) {
			lr.expandClassesWithNoConsecutiveTokensMatches(le);
			// TODO TFG
		}*/


	}
	
}
