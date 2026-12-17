/*
 *  Copyright 2018 TWO SIGMA OPEN SOURCE, LLC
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

import io.teknek.bunson.kernel.restserver.impl.BunsonServerJavalin;
import io.teknek.bunson.kernel.KernelFunctionality;
import io.teknek.bunson.kernel.restserver.impl.GetUrlArgHandler;
import io.javalin.Javalin;

public class ClojureBunsonServer extends BunsonServerJavalin {

  public ClojureBunsonServer(GetUrlArgHandler urlArgHandler) {
    super(urlArgHandler);
  }

  @Override
  public void createMapping(Javalin app, KernelFunctionality kernel) {
  }
}
