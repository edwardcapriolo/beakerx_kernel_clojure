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

import io.teknek.bunson.BaseBunsonJsonSerializer;
import io.teknek.bunson.clojure.serializers.ClojureCollectionDeserializer;
import io.teknek.bunson.clojure.serializers.ClojureMapDeserializer;
import io.teknek.bunson.clojure.serializers.ClojureTableDeserializer;
import io.teknek.bunson.jvm.serialization.BasicObjectSerializer;
import io.teknek.bunson.jvm.serialization.BunsonObjectConverter;

public class ClojureBunsonJsonSerializer extends BaseBunsonJsonSerializer {

  @Override
  protected BunsonObjectConverter createSerializer() {
    BasicObjectSerializer serializer = new BasicObjectSerializer();
    serializer.addfTypeDeserializer(new ClojureCollectionDeserializer(serializer));
    serializer.addfTypeDeserializer(new ClojureMapDeserializer(serializer));
    serializer.addfTypeDeserializer(new ClojureTableDeserializer(serializer));
    return serializer;
  }
}
