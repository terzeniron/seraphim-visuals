package com.example.seraphimvisuals.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Optional;
import net.minecraft.util.profiling.jfr.FlightProfiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FlightProfiler.class)
public interface FlightProfilerJfrFixMixin {
    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE", target = "Ljava/lang/ModuleLayer;findModule(Ljava/lang/String;)Ljava/util/Optional;"))
    private static Optional<Module> seraphimvisuals$hideJfr(ModuleLayer layer, String name, Operation<Optional<Module>> original) {
        return "jdk.jfr".equals(name) ? Optional.empty() : original.call(layer, name);
    }
}
