package com.erling.efs.fs;

import com.erling.efs.struct.FileData;

import java.io.IOException;import java.nio.charset.StandardCharsets;import java.nio.file.Files;import java.nio.file.Path;import java.util.stream.Stream;

public class ErlingFileSys {

    public static void Load(Path path, FileData fileData){
        System.out.println("Load file " + path);
    }

    public static void Read(Path path){
        try (Stream<String> lines = Files.lines(path, StandardCharsets.UTF_8)) {
            lines.forEach(System.out::println);
        } catch (IOException e) {

            throw new RuntimeException("Read file failed", e);
        }
    }

    public static void Create(Path path){
        try {
            // 确保父目录存在（如果目录树不存在，则递归创建）
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            // 创建文件（如果文件已存在，则抛出异常；若想覆盖可以用其他方式）
            Files.createFile(path);
            System.out.println("Create file " + path);
        } catch (IOException e) {
            throw new RuntimeException("Create file failed", e);
        }
    }
}
