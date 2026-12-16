package com.hssystem.common.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.hssystem.common.enums.FPGAProcessDataType;

import java.io.IOException;


public class FPGAProcessDataTypeSerializer extends JsonSerializer<FPGAProcessDataType> {
    @Override
    public  void serialize(FPGAProcessDataType value, JsonGenerator gen, SerializerProvider provider) throws IOException{
        gen.writeNumber(value.ordinal());
    }
}
