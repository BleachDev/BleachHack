package org.bleachhack.util.shader;

import com.google.gson.JsonSyntaxException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.ShaderProgram;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resources.Identifier;

import java.io.IOException;

public class ShaderLoader {

	public static ShaderProgram load(VertexFormat format, Identifier id) throws IOException {
		ResourceManager resMang = Minecraft.getInstance().getResourceManager();
		
		return new ShaderProgram(new OpenResourceManager(resMang), id.toString(), format);
	}

	public static PostEffectProcessor loadEffect(Framebuffer framebuffer, Identifier id) throws JsonSyntaxException, IOException {
		ResourceManager resMang = Minecraft.getInstance().getResourceManager();
		TextureManager texMang = Minecraft.getInstance().getTextureManager();
	
		return new PostEffectProcessor(texMang, new OpenResourceManager(resMang), framebuffer, id);
	}

}
