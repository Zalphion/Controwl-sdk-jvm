package com.zalphion.featurecontrol.dto;

import com.squareup.moshi.*;
import com.squareup.moshi.adapters.PolymorphicJsonAdapterFactory;
import com.zalphion.featurecontrol.dto.audience.AttributeRefDto;
import com.zalphion.featurecontrol.dto.audience.OperatorDto;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.math.BigDecimal;

public class JsonAdapters {

    private JsonAdapters() {}

    private static final Moshi moshi = new Moshi.Builder()
            .add(BigDecimal.class, new BigDecimalAdapter())
            .add(PolymorphicJsonAdapterFactory.of(OperatorDto.class, "type")
                    .withSubtype(OperatorDto.StringEqualTo.class, "stringEqualTo")
                    .withSubtype(OperatorDto.StringEndsWith.class, "stringEndsWith")
                    .withSubtype(OperatorDto.StringStartsWith.class, "stringStartsWith")
                    .withSubtype(OperatorDto.StringContains.class, "stringContains")
                    .withSubtype(OperatorDto.StringIn.class, "stringIn")
                    .withSubtype(OperatorDto.NumberEqualTo.class, "numberEqualTo")
                    .withSubtype(OperatorDto.NumberGreaterThan.class, "numberGreaterThan")
                    .withSubtype(OperatorDto.NumberLessThan.class, "numberLessThan")
                    .withSubtype(OperatorDto.NumberIn.class, "numberIn")
                    .withSubtype(OperatorDto.BooleanEqualTo.class, "booleanEqualTo")
                    .withSubtype(OperatorDto.StringSetContains.class, "stringSetContains")
                    .withSubtype(OperatorDto.NumberSetContains.class, "stringSetIn")
                    .withSubtype(OperatorDto.Exists.class, "exists")
            )
            .add(PolymorphicJsonAdapterFactory.of(AttributeRefDto.class, "type")
                    .withSubtype(AttributeRefDto.SubjectId.class, "subjectId")
                    .withSubtype(AttributeRefDto.Attribute.class, "attribute")
            )
            .add(PolymorphicJsonAdapterFactory.of(AttributeRefDto.class, "type")
                    .withSubtype(AttributeRefDto.SubjectId.class, "subjectId")
                    .withSubtype(AttributeRefDto.Attribute.class, "attribute")
            )
            .build();

    public static final JsonAdapter<ApplicationDto> applicationBundle = moshi.adapter(ApplicationDto.class);

    private static class BigDecimalAdapter extends JsonAdapter<BigDecimal> {

        @Override
        public BigDecimal fromJson(@NonNull JsonReader jsonReader) throws IOException {
            return switch (jsonReader.peek()) {
                case NULL -> null;
                case STRING -> new BigDecimal(jsonReader.nextString());
                case NUMBER -> BigDecimal.valueOf(jsonReader.nextLong());
                default -> throw new JsonDataException("Unexpected value for BigDecimal");
            };
        }

        @Override
        public void toJson(@NonNull JsonWriter jsonWriter, @Nullable BigDecimal bigDecimal) throws IOException {
            if (bigDecimal == null) {
                jsonWriter.nullValue();
            } else {
                jsonWriter.value(bigDecimal.toPlainString());
            }
        }
    }
}
