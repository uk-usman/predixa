package com.circleworld.predixa.data
import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.circleworld.predixa.BuildConfig
import com.google.gson.annotations.SerializedName
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

// ---------- models ----------
data class User(val id: Long, @SerializedName("full_name") val fullName: String, val email: String, val phone: String, val verified: Boolean, val tier: String)
data class AuthResp(val user: User?, @SerializedName("access_token") val access: String?, @SerializedName("refresh_token") val refresh: String?)
data class Team(val name: String, val crest: String?)
data class Score(val home: Int, val away: Int)
data class Fixture(val id: Int, val league: String, @SerializedName("league_code") val leagueCode: String, @SerializedName("kickoff_utc") val kickoff: String, val status: String, val home: Team, val away: Team, val score: Score?)
data class FixturesResp(val date: String, val stale: Boolean, val fixtures: List<Fixture>)
data class Outcome(val id: String, val label: String, val prob: Double, val odds: Double?, val scores: List<String>?)
data class Market(val key: String, val name: String, @SerializedName("min_tier") val minTier: String, val available: Boolean = true, val outcomes: List<Outcome>)
data class MarketsResp(val fixture: Fixture, val locked: Boolean, val tier: String, @SerializedName("price_note") val priceNote: String, val markets: List<Market>)
data class P1x2(@SerializedName("H") val h: Double, @SerializedName("D") val d: Double, @SerializedName("A") val a: Double)
data class KeyMarket(val market: String, val outcomes: List<Outcome>)
data class Analysis(val p1x2: P1x2, @SerializedName("xg_home") val xgHome: Double, @SerializedName("xg_away") val xgAway: Double, val confidence: String, val disclaimer: String, @SerializedName("key_markets") val keyMarkets: List<KeyMarket>)
data class FormItem(val result: String, val score: String, val vs: String)
data class MatchResp(val fixture: Fixture? = null, val id: Int, val league: String, val home: Team, val away: Team, val kickoff: String, val status: String,
    @SerializedName("home_form") val homeForm: List<FormItem>, @SerializedName("away_form") val awayForm: List<FormItem>, @SerializedName("data_available") val dataAvailable: Boolean, val analysis: Analysis?)
data class Selection(@SerializedName("fixture_id") val fixtureId: Int?, val label: String, val odds: Double, val result: String?, @SerializedName("model_prob") val modelProb: Double?)
data class Ticket(val id: Long, val kind: String?, val tier: String?, val name: String?, @SerializedName("publish_date") val date: String, @SerializedName("combined_odds") val odds: Double, val status: String, val locked: Boolean?, val selections: List<Selection>, @SerializedName("selection_count") val count: Int?)
data class TodayResp(val tier: String, val tickets: List<Ticket>, val disclaimer: String)
data class HistoryResp(val items: List<Ticket>)
data class Stats(val total: Int, val settled: Int, val won: Int, val lost: Int, val void: Int, val pending: Int, @SerializedName("win_rate") val winRate: Double?, val note: String)
data class Plan(val id: Int, val code: String, val tier: String, val name: String, val period: String, @SerializedName("price_ngn") val price: Int)
data class ConfigResp(val app: String, val plans: List<Plan>)
data class PayInit(val reference: String, @SerializedName("authorization_url") val url: String)
data class PayVerify(val status: String, val tier: String)
data class Explain(val text: String, val source: String)
data class Standing(val team: String, val crest: String?, val p: Int, val w: Int, val d: Int, val l: Int, val gf: Int, val ga: Int, val pts: Int)
data class StandingsResp(val table: List<Standing>)
data class SelReq(@SerializedName("fixture_id") val fixtureId: Int, val market: String, val outcome: String)
data class TicketReq(val name: String, val selections: List<SelReq>)
data class TicketCreated(val id: Long, @SerializedName("combined_odds") val odds: Double)
data class Notice(val id: Long, val title: String, val body: String, val category: String, @SerializedName("created_at") val createdAt: String)
data class NoticeResp(val items: List<Notice>)

interface Api {
    @POST("auth/register") suspend fun register(@Body b: Map<String, String>): AuthResp
    @POST("auth/login") suspend fun login(@Body b: Map<String, String>): AuthResp
    @POST("auth/refresh") fun refresh(@Body b: Map<String, String>): retrofit2.Call<AuthResp>
    @POST("auth/forgot") suspend fun forgot(@Body b: Map<String, String>): Map<String, Boolean>
    @POST("auth/reset") suspend fun reset(@Body b: Map<String, String>): Map<String, Boolean>
    @GET("users/me") suspend fun me(): User
    @DELETE("users/me") suspend fun deleteMe(): Map<String, Boolean>
    @GET("config") suspend fun config(): ConfigResp
    @GET("fixtures") suspend fun fixtures(@Query("date") date: String, @Query("league") league: String? = null, @Query("q") q: String? = null): FixturesResp
    @GET("fixtures/{id}") suspend fun match(@Path("id") id: Int): MatchResp
    @GET("matches/{id}/markets") suspend fun markets(@Path("id") id: Int): MarketsResp
    @POST("matches/{id}/explain") suspend fun explain(@Path("id") id: Int): Explain
    @GET("leagues/{c}/standings") suspend fun standings(@Path("c") code: String): StandingsResp
    @GET("predictions/today") suspend fun today(): TodayResp
    @GET("history") suspend fun history(@Query("status") s: String?): HistoryResp
    @GET("statistics") suspend fun stats(): Stats
    @POST("tickets") suspend fun createTicket(@Body b: TicketReq): TicketCreated
    @POST("payments/paystack/init") suspend fun payInit(@Body b: Map<String, Int>): PayInit
    @GET("payments/paystack/verify") suspend fun payVerify(@Query("reference") r: String): PayVerify
    @GET("notifications") suspend fun notices(): NoticeResp
}

// ---------- secure session ----------
object Session {
    private lateinit var prefs: android.content.SharedPreferences
    fun init(c: Context) {
        val k = MasterKey.Builder(c).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        prefs = EncryptedSharedPreferences.create(c, "px_secure", k, EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV, EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM)
    }
    var access: String? get() = prefs.getString("a", null); set(v) { prefs.edit().putString("a", v).apply() }
    var refresh: String? get() = prefs.getString("r", null); set(v) { prefs.edit().putString("r", v).apply() }
    var onboarded: Boolean get() = prefs.getBoolean("ob", false); set(v) { prefs.edit().putBoolean("ob", v).apply() }
    fun save(a: AuthResp) { access = a.access; refresh = a.refresh }
    fun clear() { prefs.edit().remove("a").remove("r").apply() }
    val loggedIn get() = refresh != null
}

object Net {
    private val plain = OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS).build()
    private val raw = Retrofit.Builder().baseUrl(BuildConfig.API_BASE).client(plain).addConverterFactory(GsonConverterFactory.create()).build().create(Api::class.java)
    private val auth = Interceptor { chain ->
        val req = chain.request().newBuilder().apply { Session.access?.let { header("Authorization", "Bearer $it") } }.build()
        var res = chain.proceed(req)
        if (res.code == 401 && Session.refresh != null && !req.url.encodedPath.contains("auth/")) {
            synchronized(this) {
                val r = raw.refresh(mapOf("refresh_token" to Session.refresh!!)).execute()
                if (r.isSuccessful && r.body()?.access != null) { Session.save(r.body()!!); res.close()
                    res = chain.proceed(req.newBuilder().header("Authorization", "Bearer ${Session.access}").build())
                } else if (r.code() == 401) Session.clear()
            }
        }
        res
    }
    val api: Api by lazy {
        val c = OkHttpClient.Builder().addInterceptor(auth).connectTimeout(15, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply { level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE }).build()
        Retrofit.Builder().baseUrl(BuildConfig.API_BASE).client(c).addConverterFactory(GsonConverterFactory.create()).build().create(Api::class.java)
    }
}
