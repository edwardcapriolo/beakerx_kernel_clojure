/*
 *  Copyright 2017 TWO SIGMA OPEN SOURCE, LLC
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package io.teknek.bunson.clojure.kernel;

import io.teknek.bunson.autocomplete.AutocompleteResult;
import io.teknek.bunson.clojure.evaluator.ClojureEvaluator;
import io.teknek.bunson.evaluator.BxInspectMock;
import io.teknek.bunson.evaluator.ClasspathScannerMock;
import io.teknek.bunson.evaluator.EvaluatorTest;
import io.teknek.bunson.evaluator.MagicCommandAutocompletePatternsMock;
import io.teknek.bunson.kernel.KernelManager;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.teknek.bunson.evaluator.EvaluatorTest.KERNEL_PARAMETERS;
import static io.teknek.bunson.evaluator.TestBunsonCellExecutor.cellExecutor;

public class ClojureAutocompleteTest {
  private static ClojureEvaluator clojureEvaluator;

  @BeforeAll
  public static void setUpClass() throws Exception {
    clojureEvaluator = new ClojureEvaluator(
            "id",
            "sid",
            cellExecutor(),
            EvaluatorTest.getTestTempFolderFactory(),
            KERNEL_PARAMETERS,
            new EvaluatorTest.BeakexClientTestImpl(),
            new MagicCommandAutocompletePatternsMock(),
            new ClasspathScannerMock(),
            new BxInspectMock()
    );
  }

  @BeforeEach
  public void setUp() throws Exception {
    ClojureKernelMock kernel = new ClojureKernelMock("id", clojureEvaluator);
    KernelManager.register(kernel);
  }

  @AfterEach
  public void tearDown() throws Exception {
    clojureEvaluator.exit();
    KernelManager.register(null);
  }

  @Test
  public void autocomplete_autocompleteResultNotEmpty() throws Exception {
    //when
    AutocompleteResult autocomplete = clojureEvaluator.autocomplete("def", 3);
    //then
    Assertions.assertThat(autocomplete.getMatches()).isNotEmpty();
    Assertions.assertThat(autocomplete.getStartIndex()).isEqualTo(0);
  }

}
