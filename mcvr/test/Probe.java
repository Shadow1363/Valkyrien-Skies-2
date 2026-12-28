/* SPDX-License-Identifier: LGPL-3.0-only */
package mcvr.smoke;
public class Probe implements net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint {
 public void onPreLaunch(){
  try{
   var core=Class.forName("org.valkyrienskies.core.impl.program.VSCoreImpl");
   Object companion=core.getField("Companion").get(null);
   companion.getClass().getMethod("loadKrunch").invoke(companion);
   var pipeline=Class.forName("org.valkyrienskies.core.impl.shadow.FQ",false,getClass().getClassLoader());
   if(java.util.Arrays.stream(pipeline.getDeclaredMethods()).noneMatch(m->m.getName().contains("mcvrNoNativeVoxels")))throw new AssertionError();
   System.out.println("PASS VS core and telemetry");
   testWorld();
   System.exit(0);
  }catch(Throwable e){e.printStackTrace();System.exit(1);}
 }
 private static void testWorld() throws Exception {
   var provider=Class.forName("org.valkyrienskies.mod.platform.VSCoreProviderImpl");
   Object core=provider.getMethod("newVSCore").invoke(provider.getDeclaredConstructor().newInstance());
   System.out.println("PASS core");
   var api=Class.forName("org.valkyrienskies.core.internal.VsiCore");
   api.getMethod("registerBlockStates",Iterable.class).invoke(core,java.util.List.of());
   var pipeline=api.getMethod("newPipeline").invoke(core);
   if(!Boolean.TRUE.equals(pipeline.getClass().getMethod("isUsingDummyPhysics").invoke(pipeline)))throw new AssertionError("Expected unsupported-physics mode");
   var world=pipeline.getClass().getMethod("getShipWorld").invoke(pipeline);
   var h=Class.forName("org.valkyrienskies.core.internal.world.VsiShipWorld");
   var range=Class.forName("org.valkyrienskies.core.api.world.LevelYRange");
   var vec=Class.forName("org.joml.Vector3dc");
   var gravity=Class.forName("org.joml.Vector3d").getConstructor(double.class,double.class,double.class).newInstance(0d,-10d,0d);
   h.getMethod("addDimension",String.class,range,vec,double.class,double.class).invoke(world,"minecraft:dimension:minecraft:overworld",range.getConstructor(int.class,int.class).newInstance(-64,319),gravity,63d,962d);
   System.out.println("PASS dimension");
   pipeline.getClass().getMethod("setArePhysicsRunning",boolean.class).invoke(pipeline,true);
   for(int tick=0;tick<40;tick++){
    pipeline.getClass().getMethod("preTickGame").invoke(pipeline);
    Class.forName("org.valkyrienskies.core.internal.world.VsiServerShipWorld").getMethod("setExecutedChunkWatchTasks",Iterable.class,Iterable.class).invoke(world,java.util.List.of(),java.util.List.of());
    pipeline.getClass().getMethod("postTickGame").invoke(pipeline);
    Thread.sleep(50);
   }
   double tps=((Number)pipeline.getClass().getMethod("computePhysTps").invoke(pipeline)).doubleValue();
   if(!(tps>0))throw new AssertionError("Inactive VS physics loop");
   System.out.println("PASS active fallback ticks "+tps);
   byte[] bytes=(byte[])api.getMethod("serializePipeline",Class.forName("org.valkyrienskies.core.internal.world.VsiPipeline")).invoke(core,pipeline);
   System.out.println("PASS saved "+bytes.length);
   api.getMethod("newPipeline",byte[].class).invoke(core,bytes);
   System.out.println("PASS restored");
 }
}
