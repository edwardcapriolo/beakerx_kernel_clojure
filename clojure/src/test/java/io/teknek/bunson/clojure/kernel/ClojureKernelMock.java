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

import io.teknek.bunson.BunsonCommRepositoryMock;
import io.teknek.bunson.KernelTest;
import io.teknek.bunson.clojure.MagicCommandConfigurationMock;
import io.teknek.bunson.evaluator.Evaluator;
import io.teknek.bunson.kernel.msg.MessageCreator;

public class ClojureKernelMock extends KernelTest {

  public ClojureKernelMock() {
    this("ClojureKernelTestId1");
  }

  public ClojureKernelMock(String id) {
    super(id, new BunsonCommRepositoryMock(), MessageCreator.get(), new MagicCommandConfigurationMock());
  }

  public ClojureKernelMock(String id, Evaluator evaluator) {
    super(id, evaluator, MessageCreator.get(), new MagicCommandConfigurationMock());
  }

}