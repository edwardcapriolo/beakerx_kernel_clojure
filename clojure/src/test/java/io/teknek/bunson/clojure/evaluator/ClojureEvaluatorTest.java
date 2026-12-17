package io.teknek.bunson.clojure.evaluator;

import io.teknek.bunson.evaluator.BaseEvaluator;
import io.teknek.bunson.evaluator.BxInspectMock;
import io.teknek.bunson.evaluator.ClasspathScannerMock;
import io.teknek.bunson.evaluator.EvaluatorBaseTest;
import io.teknek.bunson.evaluator.EvaluatorTest;
import io.teknek.bunson.evaluator.MagicCommandAutocompletePatternsMock;
import io.teknek.bunson.evaluator.TempFolderFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

import static io.teknek.bunson.evaluator.EvaluatorTest.KERNEL_PARAMETERS;
import static io.teknek.bunson.evaluator.EvaluatorTest.getTestTempFolderFactory;
import static io.teknek.bunson.evaluator.TestBunsonCellExecutor.cellExecutor;

public class ClojureEvaluatorTest extends EvaluatorBaseTest {

  private static BaseEvaluator evaluator;

  @BeforeAll
  public static void setUpClass() throws Exception {
    evaluator = new ClojureEvaluator("id",
            "sid",
            cellExecutor(),
            getTestTempFolderFactory(),
            KERNEL_PARAMETERS,
            new EvaluatorTest.BeakexClientTestImpl(),
            new MagicCommandAutocompletePatternsMock(),
            new ClasspathScannerMock(),
            new BxInspectMock());
  }

  @AfterAll
  public static void tearDown() throws Exception {
    evaluator.exit();
  }

  @Override
  protected BaseEvaluator createNewEvaluator() {
    return new ClojureEvaluator("id",
            "sid",
            cellExecutor(),
            getTestTempFolderFactory(),
            KERNEL_PARAMETERS,
            new EvaluatorTest.BeakexClientTestImpl(),
            new MagicCommandAutocompletePatternsMock(),
            new ClasspathScannerMock(),
            new BxInspectMock());
  }

  @Override
  protected BaseEvaluator createNewEvaluator(TempFolderFactory tempFolderFactory) {
    return new ClojureEvaluator("id",
            "sid",
            cellExecutor(),
            tempFolderFactory,
            KERNEL_PARAMETERS,
            new EvaluatorTest.BeakexClientTestImpl(),
            new MagicCommandAutocompletePatternsMock(),
            new ClasspathScannerMock(),
            new BxInspectMock());
  }

  @Override
  public BaseEvaluator evaluator() {
    return evaluator;
  }

  @Override
  protected String codeForDivide16By2() {
    return "(/ 16 2)";
  }

  @Override
  protected String codeForDivisionByZero() {
    return "(/ 1 0)";
  }

  @Override
  protected String codeForHello() {
    return "\"Hello\"";
  }

  @Override
  protected String codeForPrintln() {
    return "(println \"Will print\")";
  }
}
