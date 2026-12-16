package com.hssystem.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.dom4j.Attribute;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.FileInputStream;
import java.util.List;

/**
 * fastjson工具类(需要引入fastjson和dom4j的pom依赖)
 */
@Slf4j
public class FastJsonUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static Boolean isJson(Object obj) {
        try {
            if (!(obj instanceof String))return false;

            String jsonString = (String) obj;

            JsonNode jsonNode = objectMapper.readTree(jsonString);
            return jsonNode.isObject() || jsonNode.isArray();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * String 转 fastjson
     */

    public static JSONObject stringToFastJson(String message) {
        try {
            if (message == null) return null;
            return JSONObject.parseObject(message);
        } catch (Exception e) {
            log.error("FastJsonUtil stringToFastJson Exception", e);
            return null;
        }
    }

    /**
     * fastjson 转 String
     */

    public static String fastJsonToString(Object o) {
        try {
            if (o == null) return null;
            return JSONObject.toJSONString(o);
        } catch (Exception e) {
            log.error("FastJsonUtil fastJsonToString Exception", e);
            return null;
        }
    }

    public static JSONObject objectToFastJson(Object obj) {
        try {
            String jsonString = JSONObject.toJSONString(obj);
            return JSONObject.parseObject(jsonString);
        } catch (Exception e) {
            log.error("FastJsonUtil objectToFastJson Exception", e);
            return null;
        }
    }


    /**
     * xml转fastjson
     *
     * @param xml 待转换数据xml字符串
     * @return JSONObject对象
     */
    public static JSONObject xmlToFastJson(String xml) {
        try {
            Document doc = DocumentHelper.parseText(xml);
            Element root = doc.getRootElement();
            String name = root.getName();
            JSONObject jsonObj = new JSONObject();
            jsonObj.put(name, processElement(root));
            return jsonObj;
        } catch (Exception e) {
            log.error("FastJsonUtil xmlToFastJson Exception", e);
            return null;
        }
    }

    public static JSONObject processElement(Element element) {

        try {
            JSONObject jsonObj = new JSONObject();

            //处理属性
            List<Attribute> listAttribute = element.attributes();
            for (Attribute attr : listAttribute) {
                jsonObj.put(attr.getName(), attr.getValue());
            }

            //处理子元素
            List<Element> childElements = element.elements();
            if (childElements.isEmpty()) {
                String text = element.getTextTrim();
                if (!text.isEmpty()) jsonObj.put("#text", text);
            } else {
                for (Element childElement : childElements) {
                    String childName = childElement.getName();
                    if (jsonObj.containsKey(childName)) {
                        Object existingObj = jsonObj.get(childName);
                        if (existingObj instanceof JSONArray) {
                            ((JSONArray) existingObj).add(processElement(childElement));
                        } else {
                            JSONArray jsonArray = new JSONArray();
                            jsonArray.add(existingObj);
                            jsonArray.add(processElement(childElement));
                            jsonObj.put(childName, jsonArray);
                        }
                    } else {
                        jsonObj.put(childName, processElement(childElement));
                    }
                }
            }
            return jsonObj;
        } catch (Exception e) {
            log.error("FastJsonUtil processElement Exception", e);
            return null;
        }

    }

    /**
     * 读取xml文件，转fastjson
     *
     * @param xmFile 待解析xml文件路径
     * @return JSONObject对象
     */
    public static JSONObject xmlFileToFastJson(String xmFile) {
        try {
            // 获取输入流
            FileInputStream fis = new FileInputStream(xmFile);
            // 创建xml读取对象
            SAXReader saxReader = new SAXReader();
            // 读取并获取文档
            Document doc = saxReader.read(fis);
            Element root = doc.getRootElement();
            String name = root.getName();
            JSONObject jsonObj = new JSONObject();
            jsonObj.put(name, processElement(root));
            return jsonObj;
        } catch (Exception e) {
            log.error("FastJsonUtil xmlToFastJson Exception", e);
            return null;
        }
    }
}