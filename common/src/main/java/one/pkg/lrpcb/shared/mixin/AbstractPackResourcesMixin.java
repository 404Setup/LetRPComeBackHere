package one.pkg.lrpcb.shared.mixin;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.SharedConstants;
import net.minecraft.server.packs.AbstractPackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.util.GsonHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.Reader;

@Mixin(AbstractPackResources.class)
public class AbstractPackResourcesMixin {
    @Redirect(method = "getMetadataFromStream", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/GsonHelper;parse(Ljava/io/Reader;)Lcom/google/gson/JsonObject;"))
    private static JsonObject app$inject(Reader pReader, @Local(argsOnly = true) MetadataSectionType<?> type) {
        JsonObject jsonobject = GsonHelper.parse(pReader);
        if (type.name().equals("pack")) {
            if (jsonobject.has("pack")) app$modIt(jsonobject.getAsJsonObject("pack"));
            else app$modIt(jsonobject);
        }
        return jsonobject;
    }

    @Unique
    private static int app$getFormat(JsonObject jsonObject, String key) {
        JsonElement element = jsonObject.remove(key);
        if (element != null) return element.getAsInt();
        return 0;
    }

    @Unique
    private static void app$modIt(JsonObject jsonObject) {
        int minInt = app$getFormat(jsonObject, "min_format");
        int maxInt = app$getFormat(jsonObject, "max_format");
        if (maxInt != 0 && minInt != 0) {
            if (!jsonObject.has("pack_format")) jsonObject.addProperty("pack_format", minInt);
            if (!jsonObject.has("supported_formats")) {
                var supportedFormats = new JsonObject();
                supportedFormats.addProperty("min_inclusive", minInt <= maxInt ? minInt : app$getPackFormat());
                supportedFormats.addProperty("max_inclusive", maxInt >= minInt ? maxInt : app$getPackFormat());
                jsonObject.add("supported_formats", supportedFormats);
            }
        }
    }

    @Unique
    private static int app$getPackFormat() {
        return SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES);
    }
}
