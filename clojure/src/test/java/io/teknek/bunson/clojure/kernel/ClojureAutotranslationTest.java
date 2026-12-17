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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.teknek.bunson.AutotranslationServiceTestMock;
import io.teknek.bunson.BunsonCommRepositoryMock;
import io.teknek.bunson.BunsonServerMock;
import io.teknek.bunson.KernelSetUpFixtureTest;
import io.teknek.bunson.KernelTest;
import io.teknek.bunson.NamespaceClient;
import io.teknek.bunson.RuntimetoolsMock;
import io.teknek.bunson.clojure.MagicCommandConfigurationMock;
import io.teknek.bunson.clojure.evaluator.ClojureEvaluator;
import io.teknek.bunson.evaluator.BxInspectMock;
import io.teknek.bunson.evaluator.ClasspathScannerMock;
import io.teknek.bunson.kernel.BxKernelRunner;
import io.teknek.bunson.kernel.CloseKernelAction;
import io.teknek.bunson.kernel.Configuration;
import io.teknek.bunson.kernel.CustomMagicCommandsEmptyImpl;
import io.teknek.bunson.kernel.Kernel;
import io.teknek.bunson.kernel.KernelSocketsFactory;
import io.teknek.bunson.kernel.comm.Comm;
import io.teknek.bunson.message.Message;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Optional;

import static io.teknek.bunson.MessageFactoryTest.getExecuteRequestMessage;
import static io.teknek.bunson.evaluator.EvaluatorResultTestWatcher.waitForIdleMessage;
import static io.teknek.bunson.evaluator.EvaluatorResultTestWatcher.waitForResult;
import static io.teknek.bunson.evaluator.EvaluatorTest.KERNEL_PARAMETERS;
import static io.teknek.bunson.evaluator.EvaluatorTest.getCacheFolderFactory;
import static io.teknek.bunson.evaluator.EvaluatorTest.getTestTempFolderFactory;
import static io.teknek.bunson.evaluator.TestBunsonCellExecutor.cellExecutor;
import static org.assertj.core.api.Assertions.assertThat;

public class ClojureAutotranslationTest extends KernelSetUpFixtureTest {

  private AutotranslationServiceTestMock autotranslationService;

  public ClojureAutotranslationTest() {
    super(new BxKernelRunner());
  }

  @Override
  protected Kernel createKernel(String sessionId, KernelSocketsFactory kernelSocketsFactory, CloseKernelAction closeKernelAction) {
    autotranslationService = new AutotranslationServiceTestMock();
    NamespaceClient nc = new NamespaceClient(autotranslationService, new ClojureBunsonJsonSerializer(), new BunsonCommRepositoryMock());
    MagicCommandConfigurationMock commandConfiguration = new MagicCommandConfigurationMock();
    ClojureEvaluator evaluator = new ClojureEvaluator(
            sessionId,
            sessionId,
            cellExecutor(),
            getTestTempFolderFactory(),
            KERNEL_PARAMETERS,
            nc,
            commandConfiguration.patterns(),
            new ClasspathScannerMock(),
            new BxInspectMock());
    return new Clojure(sessionId,
            evaluator,
            new Configuration(
                    kernelSocketsFactory,
                    closeKernelAction,
                    getCacheFolderFactory(),
                    new CustomMagicCommandsEmptyImpl(),
                    new BunsonCommRepositoryMock(),
                    BunsonServerMock.create(),
                    commandConfiguration,
                    new KernelTest.BunsonJsonMock(),
                    new RuntimetoolsMock()));
  }

  @Test
  public void autotranslationSetAndGet() throws Exception {
    //given
    String code = "" +
            "(bunson :set \"foo\" 123)\n" +
            "(bunson :get \"foo\" )";
    Message message = getExecuteRequestMessage(code);
    //when
    kernelSocketsService.handleMsg(message);
    //then
    Optional<Message> idleMessage = waitForIdleMessage(kernelSocketsService.getKernelSockets());
    assertThat(idleMessage).isPresent();
    Optional<Message> result = waitForResult(kernelSocketsService.getKernelSockets());
    verifySetAndGetResult(result.get());
  }

  private void verifySetAndGetResult(Message message) {
    Map actual = ((Map) message.getContent().get(Comm.DATA));
    String value = (String) actual.get("text/plain");
    assertThat(value).isNotEmpty();
    assertThat(value).contains("123");
  }

  @Test
  public void transformFromJsonToClojureObject() throws Exception {
    //given
    autotranslationService.update("person", persons());
    //when
    String code = "(((bunson :get \"person\") 1) \"firstName\")";
    Message message = getExecuteRequestMessage(code);
    kernelSocketsService.handleMsg(message);
    //then
    Optional<Message> idleMessage = waitForIdleMessage(kernelSocketsService.getKernelSockets());
    assertThat(idleMessage).isPresent();
    Optional<Message> result = waitForResult(kernelSocketsService.getKernelSockets());
    verifyClojureObject(result.get());
  }

  private String persons() {
    LinkedList<Map> maps = new LinkedList<>();
    maps.addFirst(person("Amanda", "Smith", 33));
    maps.addFirst(person("John", "Doe", 26));
    ObjectMapper objectMapper = new ObjectMapper();
    try {
      return objectMapper.writeValueAsString(maps);
    } catch (JsonProcessingException e) {
      throw new RuntimeException();
    }
  }

  private Map person(String firstName, String lastName, int age) {
    HashMap hashMap = new HashMap();
    hashMap.put("firstName", firstName);
    hashMap.put("lastName", lastName);
    hashMap.put("age", age);
    return hashMap;
  }

  private void verifyClojureObject(Message message) {
    Map actual = ((Map) message.getContent().get(Comm.DATA));
    String value = (String) actual.get("text/plain");
    assertThat(value).isNotEmpty();
    assertThat(value).contains("Amanda");
  }
}
