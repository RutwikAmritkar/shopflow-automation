package com.shopflow.tests.api.brands;

import com.shopflow.api.assertions.ApiAssertions;
import com.shopflow.api.models.response.BrandResponse;
import com.shopflow.api.models.response.BrandsResponse;
import com.shopflow.tests.api.BaseApiTest;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class BrandApiTest extends BaseApiTest {

    @Test(groups = {"api", "smoke", "regression", "positive", "contract", "brands"})
    public void getAllBrandsReturnsValidListAndSchema() {
        Response response = brandClient.getAllBrands();

        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 200);
        ApiAssertions.assertSchema(response, "schemas/brands-response.schema.json");

        BrandsResponse brands = brandClient.deserialize(response, BrandsResponse.class);
        assertThat(brands.brands()).isNotEmpty();

        Set<Integer> ids = new HashSet<>();
        for (BrandResponse brand : brands.brands()) {
            assertThat(ids.add(brand.id())).as("Brand ID should be unique: %d", brand.id()).isTrue();
            assertThat(brand.brand()).isNotBlank();
        }
    }

    @Test(groups = {"api", "regression", "negative", "contract", "brands"})
    public void putAllBrandsReturnsMethodNotSupported() {
        Response response = brandClient.putAllBrandsUnsupported();

        ApiAssertions.assertHttpStatus(response, 200);
        ApiAssertions.assertApplicationResponseCode(response, 405);
        ApiAssertions.assertResponseMessage(response, "This request method is not supported.");
        ApiAssertions.assertSchema(response, "schemas/api-status.schema.json");
    }
}
