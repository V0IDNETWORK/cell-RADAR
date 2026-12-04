package com.cellradar.data.remote;
import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;
public interface OpenCellIdApi {
    @GET("cell/get") Call<JsonObject> getCell(@Query("key") String key,@Query("mcc") String mcc,@Query("mnc") String mnc,
        @Query("lac") String areaCode,@Query("cellid") String cellId,@Query("radio") String radio,@Query("format") String format);
}
