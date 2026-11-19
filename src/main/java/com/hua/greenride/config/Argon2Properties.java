package com.hua.greenride.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import com.password4j.types.Argon2;

@ConfigurationProperties("password4j.argon2")
public class Argon2Properties {
    private int memory;
    private int iterations;
    private int parallelism;
    private int length;
    private Argon2 type;

	public int getMemory() {
		return memory;
	}
    
	public int getIterations() {
		return iterations;
	}
    
	public int getParallelism() {
		return parallelism;
	}
    
	public int getLength() {
		return length;
	}
    
	public Argon2 getType() {
		return type;
	}
}
