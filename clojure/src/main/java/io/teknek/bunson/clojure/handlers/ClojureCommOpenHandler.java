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
package io.teknek.bunson.clojure.handlers;

import io.teknek.bunson.kernel.comm.AutotranslationHandler;
import io.teknek.bunson.kernel.comm.KernelControlCommandListHandler;
import io.teknek.bunson.kernel.comm.TargetNamesEnum;
import io.teknek.bunson.kernel.handler.CommOpenHandler;
import io.teknek.bunson.kernel.KernelFunctionality;
import io.teknek.bunson.handler.Handler;
import io.teknek.bunson.message.Message;

public class ClojureCommOpenHandler extends CommOpenHandler{

 private Handler<?>[] KERNEL_CONTROL_CHANNEL_HANDLERS = {
     new KernelControlCommandListHandler(kernel)};

  private Handler<?>[] AUTOTRANSLATION_HANDLER = {
          new AutotranslationHandler(kernel)};

  public ClojureCommOpenHandler(KernelFunctionality kernel) {
    super(kernel);
  }

  public Handler<Message>[] getKernelControlChanelHandlers(String targetName){
    if(TargetNamesEnum.KERNEL_CONTROL_CHANNEL.getTargetName().equalsIgnoreCase(targetName)){
      return (Handler<Message>[]) KERNEL_CONTROL_CHANNEL_HANDLERS;
    }else if (TargetNamesEnum.BUNSON_AUTOTRANSLATION.getTargetName().equalsIgnoreCase(targetName)) {
      return (Handler<Message>[]) AUTOTRANSLATION_HANDLER;
    }else{
      return (Handler<Message>[]) new Handler<?>[0];
    }
  }

}
