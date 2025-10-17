package redactedrice.universalrandomizer.functional;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import redactedrice.modularparser.comment.DefaultMutliLineCommentLineModifier;
import redactedrice.modularparser.comment.DefaultSingleLineCommentLineModifier;
import redactedrice.modularparser.core.LogSupporter.LogLevel;
import redactedrice.modularparser.core.ModularParser;
import redactedrice.modularparser.lineformer.DefaultGroupingLineModifier;
import redactedrice.modularparser.lineformer.DefaultLineFormerSupporter;
import redactedrice.modularparser.lineformer.Grouper;
import redactedrice.modularparser.lineparser.DefaultLineParserSupporter;
import redactedrice.modularparser.literal.DefaultBoolLiteralParser;
import redactedrice.modularparser.literal.DefaultChainingChainableLiteralParser;
import redactedrice.modularparser.literal.DefaultCharLiteralParser;
import redactedrice.modularparser.literal.DefaultLiteralSupporter;
import redactedrice.modularparser.literal.DefaultNumberLiteralParser;
import redactedrice.modularparser.log.DefaultCacheLogHandler;
import redactedrice.modularparser.log.DefaultLogSupporter;
import redactedrice.modularparser.reserved.DefaultReservedWordSupporter;
import redactedrice.modularparser.scope.DefaultScopeSupporter;
import redactedrice.modularparser.scope.DefaultScopedVarConstParser;
import redactedrice.universalrandomizer.parser.objects.ConditionParser;
import redactedrice.universalrandomizer.parser.objects.GetterParser;
import redactedrice.universalrandomizer.parser.objects.RandomizeParser;
import redactedrice.universalrandomizer.parser.objects.SetterParser;
import redactedrice.universalrandomizer.parser.objects.SinglePoolParser;
import redactedrice.universalrandomizer.parser.stream.ForEachParser;
import redactedrice.universalrandomizer.parser.stream.KeepParser;
import redactedrice.universalrandomizer.parser.stream.SelectParser;
import redactedrice.universalrandomizer.testsupport.SimpleObject;
import redactedrice.universalrandomizer.testsupport.SimpleObjectLiteralParser;
import redactedrice.universalrandomizer.testsupport.SimpleObjectUtils;

class AdvancedParsingTests {
    ModularParser parser;
    DefaultLineFormerSupporter reader;
    DefaultScopedVarConstParser varParser;
    DefaultScopedVarConstParser constParser;
    DefaultCacheLogHandler logger;
    Random rand;

    @BeforeEach
    void setup() {
        rand = mock(Random.class);
        parser = new ModularParser();
        reader = new DefaultLineFormerSupporter();
        parser.addModule(reader);
        parser.addModule(new DefaultLineParserSupporter());
        parser.addModule(new DefaultLiteralSupporter());
        parser.addModule(new DefaultReservedWordSupporter());
        parser.addModule(new DefaultLogSupporter());

        logger = new DefaultCacheLogHandler();
        logger.enableAll(false);
        logger.enable(LogLevel.ERROR, true);
        logger.enable(LogLevel.ABORT, true);
        parser.addModule(logger);

        parser.addModule(new DefaultSingleLineCommentLineModifier("DoubleSlashComments", "//"));
        parser.addModule(
                new DefaultMutliLineCommentLineModifier("MutlilineSlashStarComments", "/*", "*/"));
        DefaultScopeSupporter scope = new DefaultScopeSupporter(true);
        scope.pushScope("global");
        scope.pushScope("file");
        parser.addModule(scope);

        Grouper parenGrouper = new DefaultGroupingLineModifier("BasicParenthesisModule", "(", ")",
                false);
        // Don't set as static default to prevent interfering with other tests
        parser.addModule(parenGrouper);

        parser.addModule(new DefaultChainingChainableLiteralParser("BasicQueueArrowChainer", "->",
                true, parser));
        parser.addModule(new DefaultNumberLiteralParser());
        parser.addModule(new DefaultCharLiteralParser());
        parser.addModule(new DefaultBoolLiteralParser());
        parser.addModule(new SimpleObjectLiteralParser(parenGrouper));

        parser.addModule(new GetterParser(parenGrouper));
        parser.addModule(new SinglePoolParser(parenGrouper));
        parser.addModule(new RandomizeParser(rand, parenGrouper));
        parser.addModule(new ConditionParser(parenGrouper));

        parser.addModule(new SelectParser(parenGrouper));
        parser.addModule(new KeepParser(parenGrouper));
        parser.addModule(new ForEachParser(parenGrouper));
        parser.addModule(new SetterParser(parenGrouper));

        varParser = new DefaultScopedVarConstParser("BasicVarHandler", true, "var");
        parser.addModule(varParser);
        constParser = new DefaultScopedVarConstParser("BasicConstHandler", false, "const");
        parser.addModule(constParser);
    }

    @SuppressWarnings("unchecked")
    @Test
    void nestedObjs_assignChainedValue() {
        String script = """
                        var intStream = keep(from soList, where condition(intField, <, 4)) -> Select(by intField)
                        """;

        parser.configureModules();

        List<SimpleObject> soList = SimpleObjectUtils.soList(10);
        varParser.setVariable("global", "soList", soList);

        List<Integer> expectedInts = new LinkedList<>();
        for (SimpleObject so : soList) {
            if (so.intField < 4) {
                expectedInts.add(so.intField);
            }
        }

        // Run parser
        reader.setReader(new BufferedReader(new StringReader(script)));
        boolean result = parser.parse();
        String logs = logger.getLogsCombined();
        assertTrue(logs.isBlank(), logs);
        assertTrue(result);

        // can't really verify the setter either - get class returns lambda
        Collection<Integer> intStream = ((Stream<Integer>) varParser.getVariableValue("intStream")
                .getValue()).toList();
        assertEquals(expectedInts.size(), intStream.size());
        assertIterableEquals(expectedInts, intStream);

    }

    @SuppressWarnings("unchecked")
    @Test
    void forEach_collection() {
        String script = """
                        var soIntList = soList -> foreach(do intField)
                        """;

        parser.configureModules();

        List<SimpleObject> soList = SimpleObjectUtils.soList(3);
        varParser.setVariable("global", "soList", soList);

        List<Integer> expectedInts = new LinkedList<>();
        for (SimpleObject so : soList) {
            expectedInts.add(so.intField);
        }

        // Run parser
        reader.setReader(new BufferedReader(new StringReader(script)));
        boolean result = parser.parse();
        String logs = logger.getLogsCombined();
        assertTrue(logs.isBlank(), logs);
        assertTrue(result);

        // can't really verify the setter either - get class returns lambda
        Collection<Integer> soIntList = (Collection<Integer>) varParser
                .getVariableValue("soIntList").getValue();
        assertEquals(3, soIntList.size());
        assertIterableEquals(expectedInts, soIntList);

    }
}
