/* SPDX-License-Identifier: LGPL-3.0-only */
package org.valkyrienskies.mcvr;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class PipelinePlugin implements IMixinConfigPlugin {
    private static final String CORE = "org/valkyrienskies/core/impl/shadow/";
    public void onLoad(String pkg) {}
    public String getRefMapperConfig() { return null; }
    public boolean shouldApplyMixin(String target, String mixin) { return true; }
    public void acceptTargets(Set<String> own, Set<String> other) {}
    public List<String> getMixins() { return null; }
    public void postApply(String name, ClassNode node, String mixin, IMixinInfo info) {}

    // 2.4.11 creates the pool just outside its own unsupported-physics handler.
    // Route only the missing-Krunch exception from that one call to the same
    // handler. Never construct a fake pool or swallow unrelated world errors.
    public void preApply(String name, ClassNode node, String mixin, IMixinInfo info) {
        // VS 2.4.11 ships a dummy allocator whose only method throws
        // NotImplementedError. Its dummy registry accepts the companion
        // empty HB object without reading native memory.
        if (mixin.endsWith(".FallbackBuffer")) {
            if (!node.name.equals(CORE+"HC")) throw new IllegalStateException(name);
            for (MethodNode method : node.methods) {
                if (!method.name.equals("a") || !method.desc.equals("(I)L"+CORE+"Hm;")) continue;
                method.instructions.clear();
                method.tryCatchBlocks.clear();
                if (method.localVariables!=null) method.localVariables.clear();
                method.instructions.add(new TypeInsnNode(Opcodes.NEW,CORE+"HB"));
                method.instructions.add(new InsnNode(Opcodes.DUP));
                method.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL,CORE+"HB","<init>","()V",false));
                method.instructions.add(new InsnNode(Opcodes.ARETURN));
                return;
            }
            throw new IllegalStateException("Unrecognized dummy allocator");
        }
        if (!mixin.endsWith(".Pipeline")) return;
        if (!node.name.equals(CORE+"FN")) throw new IllegalStateException(name);
        for (MethodNode method : node.methods) {
            if (!method.name.equals("<init>")) continue;
            for (AbstractInsnNode op : method.instructions) {
                if (!(op instanceof MethodInsnNode call) || call.getOpcode()!=Opcodes.INVOKESTATIC
                    || !call.owner.equals(CORE+"Ix") || !call.name.equals("a")
                    || !call.desc.equals("(I)L"+CORE+"Hd;")) continue;
                for (TryCatchBlockNode block : List.copyOf(method.tryCatchBlocks)) {
                    if (!"java/lang/Exception".equals(block.type)) continue;
                    int gap=method.instructions.indexOf(block.start)-method.instructions.indexOf(call);
                    if (gap<=0 || gap>12) continue;
                    LabelNode start=new LabelNode(), end=new LabelNode();
                    method.instructions.insertBefore(call,start);
                    method.instructions.insert(call,end);
                    method.tryCatchBlocks.add(new TryCatchBlockNode(start,end,block.handler,CORE+"Iw"));
                    return;
                }
            }
        }
        throw new IllegalStateException("Unrecognized VS 2.4.11 physics constructor");
    }
}
