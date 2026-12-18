package com.example.wuaiagent;

import cn.hutool.core.lang.Assert;
import com.example.wuaiagent.tools.FileOperationTool;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class FileOperationToolTest {

    @Test
    public void testReadFile() {
        FileOperationTool tool = new FileOperationTool();
        String fileName = "这是测试.txt";
        String result = tool.readFile(fileName);
        Assert.notNull(result);
    }

    @Test
    public void testWriteFile() {
        FileOperationTool tool = new FileOperationTool();
        String fileName = "这是测试.txt";
        String content = "测试下能不能用啊";
        String result = tool.writeFile(fileName, content);
        Assert.notNull(result);
    }
}

