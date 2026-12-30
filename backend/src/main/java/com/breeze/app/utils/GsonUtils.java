package com.breeze.app.utils;

import com.google.gson.*;

import java.text.SimpleDateFormat;
import java.util.Date;

public class GsonUtils {
    private GsonUtils(){}


    /**
     * 指定json的生成形式，保留空，日期格式化
     * @return
     */
    public static Gson getGson(){
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.serializeNulls();//保留空属性
        // 自定义Date类型的序列化和反序列化
        gsonBuilder.registerTypeAdapter(Date.class, (JsonSerializer<Date>) (src, typeOfSrc, context) -> {
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String formattedDate = formatter.format(src);
            return new JsonPrimitive(formattedDate);
        });
        gsonBuilder.registerTypeAdapter(Date.class, (JsonDeserializer<Date>) (json, typeOfT, context) -> {
            try {
                SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                return formatter.parse(json.getAsString());
            } catch (Exception e) {
                return null;
            }
        });
        return gsonBuilder.create();
    }
}
