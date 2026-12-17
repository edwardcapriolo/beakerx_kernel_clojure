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

import clojure.lang.LazySeq;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.teknek.bunson.BunsonCommRepository;
import io.teknek.bunson.CommRepository;
import io.teknek.bunson.DisplayerDataMapper;
import io.teknek.bunson.NamespaceClient;
import io.teknek.bunson.clojure.evaluator.ClojureEvaluator;
import io.teknek.bunson.clojure.handlers.ClojureCommOpenHandler;
import io.teknek.bunson.clojure.handlers.ClojureKernelInfoHandler;
import io.teknek.bunson.evaluator.BxInspect;
import io.teknek.bunson.evaluator.ClasspathScannerImpl;
import io.teknek.bunson.evaluator.Evaluator;
import io.teknek.bunson.handler.KernelHandler;
import io.teknek.bunson.kernel.BunsonJsonConfig;
import io.teknek.bunson.kernel.BxKernelRunner;
import io.teknek.bunson.kernel.Configuration;
import io.teknek.bunson.kernel.CustomMagicCommandsEmptyImpl;
import io.teknek.bunson.kernel.EvaluatorParameters;
import io.teknek.bunson.kernel.Kernel;
import io.teknek.bunson.kernel.KernelConfigurationFile;
import io.teknek.bunson.kernel.KernelSocketsFactoryImpl;
import io.teknek.bunson.kernel.handler.CommOpenHandler;
import io.teknek.bunson.kernel.magic.autocomplete.MagicCommandAutocompletePatternsImpl;
import io.teknek.bunson.kernel.magic.command.FileServiceImpl;
import io.teknek.bunson.kernel.magic.command.MagicCommandConfiguration;
import io.teknek.bunson.kernel.magic.command.MagicCommandConfigurationImpl;
import io.teknek.bunson.kernel.magic.command.MavenJarResolverServiceImpl;
import io.teknek.bunson.kernel.magic.command.functionality.ClasspathAddMvnMagicCommand;
import io.teknek.bunson.kernel.restserver.impl.GetUrlArgHandler;
import io.teknek.bunson.message.Message;
import io.teknek.bunson.mimetype.MIMEContainer;
import jupyter.Displayer;
import jupyter.Displayers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static io.teknek.bunson.DefaultJVMVariables.IMPORTS;
import static io.teknek.bunson.kernel.Utils.uuid;
import static java.util.Arrays.stream;

public class Clojure extends Kernel {

  public Clojure(final String sessionId, final Evaluator evaluator, Configuration configuration) {
    super(sessionId, evaluator, configuration);
  }

  @Override
  public CommOpenHandler getCommOpenHandler(Kernel kernel) {
    return new ClojureCommOpenHandler(kernel);
  }

  @Override
  public KernelHandler<Message> getKernelInfoHandler(Kernel kernel) {
    return new ClojureKernelInfoHandler(kernel);
  }

  public static void main(final String[] args) {
    new BxKernelRunner().run(() -> {
      String id = uuid();
      CommRepository bunsonXCommRepository = new BunsonCommRepository();
      KernelConfigurationFile configurationFile = new KernelConfigurationFile(args);
      KernelSocketsFactoryImpl kernelSocketsFactory = new KernelSocketsFactoryImpl(
              configurationFile);

      NamespaceClient namespaceClient = NamespaceClient.create(id, configurationFile, new ClojureBunsonJsonSerializer(), bunsonXCommRepository);
      MagicCommandConfiguration magicConfiguration = new MagicCommandConfigurationImpl(new FileServiceImpl(), new MavenJarResolverServiceImpl(), new MagicCommandAutocompletePatternsImpl());
      ClojureEvaluator evaluator = new ClojureEvaluator(id,
              id,
              getKernelParameters(),
              namespaceClient,
              magicConfiguration.patterns(),
              new ClasspathScannerImpl(),
              new BxInspect(BxInspect.getInspectFile()));
      return new Clojure(id,
              evaluator,
              new Configuration(
                      kernelSocketsFactory,
                      new CustomMagicCommandsEmptyImpl(),
                      bunsonXCommRepository,
                      new ClojureBunsonServer(new GetUrlArgHandler(namespaceClient)),
                      magicConfiguration,
                      new BunsonJsonConfig()
              ));
    });
  }

  @Override
  protected void configureMagicCommands() {
    super.configureMagicCommands();
    ClasspathAddMvnMagicCommand mvnMagicCommand = (ClasspathAddMvnMagicCommand) magicCommandConfiguration().getClasspathAddMvnMagicCommand(this);
    mvnMagicCommand.addRepo("clojureRepo", "https://clojars.org/repo");
  }

  @Override
  protected void configureJvmRepr() {
    Displayers.register(LazySeq.class, new Displayer<LazySeq>() {
      @Override
      public Map<String, String> display(LazySeq value) {
        return new HashMap<String, String>() {{
          List<String> collect = stream(value.toArray()).map(Object::toString).collect(Collectors.toList());
          put(MIMEContainer.MIME.TEXT_PLAIN, new ArrayList<>(collect).toString());
        }};
      }
    });
    DisplayerDataMapper.register(converter);
  }

  private static ObjectMapper mapper = new ObjectMapper();

  private static DisplayerDataMapper.Converter converter = data -> {
    if (data instanceof Collection) {
      String json = mapper.writeValueAsString(data);
      return mapper.readValue(json, Object.class);
    }
    return data;
  };

  private static EvaluatorParameters getKernelParameters() {
    HashMap<String, Object> kernelParameters = new HashMap<>();
    kernelParameters.put(IMPORTS, new ClojureDefaultVariables().getImports());
    return new EvaluatorParameters(kernelParameters);
  }
}
