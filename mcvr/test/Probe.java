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
   System.exit(0);
  }catch(Throwable e){e.printStackTrace();System.exit(1);}
 }
}
