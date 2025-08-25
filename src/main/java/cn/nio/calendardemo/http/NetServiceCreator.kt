package cn.nio.calendardemo.http

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 *
 * @author forchan
 * create at 创建网络服务$ $
 */
object NetServiceCreator {
    //基础请求路径
    private const val BASE_URL = "https://timor.tech/api/"

    //创建okhttp实例
    private val httpClient = OkHttpClient().newBuilder().apply {
        //设置链接和读取超时时间
        connectTimeout(6, TimeUnit.SECONDS)
        readTimeout(6, TimeUnit.SECONDS)

        //添加日志拦截器
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        addInterceptor(loggingInterceptor)
        addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader(
                    "User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36"
                ) // 模拟 Chrome 浏览器
                .addHeader("Content-Type", "application/json") // 新增该头
                .build()
            chain.proceed(request)
        }
    }.build()

    //构建retrofit实例
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create())   //设置json解析库)
        .build()

    fun <T> create(serviceClass: Class<T>): T = retrofit.create(serviceClass)


    inline fun <reified T> create(): T = create(T::class.java)

}