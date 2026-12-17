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

import io.teknek.bunson.DefaultJVMVariables;

public class ClojureDefaultVariables extends DefaultJVMVariables {

  public ClojureDefaultVariables() {
    removeImports(
        "io.teknek.bunson.chart.legend.*",
        "io.teknek.bunson.chart.categoryplot.plotitem.*",
        "io.teknek.bunson.table.*",
        "io.teknek.bunson.chart.xychart.*",
        "io.teknek.bunson.chart.categoryplot.*",
        "io.teknek.bunson.chart.xychart.plotitem.*",
        "io.teknek.bunson.chart.histogram.*",
        "io.teknek.bunson.chart.treemap.*",
        "net.sf.jtreemap.swing.*",
        "io.teknek.bunson.chart.treemap.util.*"
        );
  }

}