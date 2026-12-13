package com.circleworld.predixa.ui
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.circleworld.predixa.data.*
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface UiState<out T> { data object Loading : UiState<Nothing>; data class Ok<T>(val v: T) : UiState<T>; data class Err(val msg: String) : UiState<Nothing> }
fun Throwable.friendly(): String = when (this) {
    is IOException -> "No connection. Check your internet and retry."
    is retrofit2.HttpException -> try { com.google.gson.JsonParser.parseString(response()?.errorBody()?.string()).asJsonObject["error"].asString } catch (e: Exception) { "Server error (${code()})" }
    else -> "Something went wrong."
}
/** Tiny loader: holds state for one request, with retry. */
class Loader<T>(private val scope: kotlinx.coroutines.CoroutineScope, private val call: suspend () -> T) {
    var state by mutableStateOf<UiState<T>>(UiState.Loading); private set
    fun load() { state = UiState.Loading; scope.launch { state = try { UiState.Ok(call()) } catch (e: Exception) { UiState.Err(e.friendly()) } } }
}
class AppVm : ViewModel() {
    var user by mutableStateOf<User?>(null); var plans by mutableStateOf<List<Plan>>(emptyList()); var authError by mutableStateOf<String?>(null); var busy by mutableStateOf(false)
    var pendingRef by mutableStateOf<String?>(null)
    val tier get() = user?.tier ?: "free"
    val ticketSel = mutableStateListOf<Pair<Fixture, Pair<Market, Outcome>>>()   // VIP builder slip
    fun <T> loader(call: suspend () -> T) = Loader(viewModelScope, call)
    fun refreshUser() = viewModelScope.launch { try { user = Net.api.me(); plans = Net.api.config().plans } catch (_: Exception) {} }
    fun auth(register: Boolean, f: Map<String, String>, done: () -> Unit) { busy = true; authError = null; viewModelScope.launch {
        try { val r = if (register) Net.api.register(f) else Net.api.login(f); Session.save(r); user = r.user; plans = runCatching { Net.api.config().plans }.getOrDefault(emptyList()); done() }
        catch (e: Exception) { authError = e.friendly() }; busy = false } }
    fun logout() { Session.clear(); user = null }
    fun deleteAccount(done: () -> Unit) = viewModelScope.launch { try { Net.api.deleteMe(); logout(); done() } catch (_: Exception) {} }
    fun forgot(email: String, done: () -> Unit) = viewModelScope.launch { runCatching { Net.api.forgot(mapOf("email" to email)) }; done() }
    fun startPay(planId: Int, open: (String) -> Unit, err: (String) -> Unit) = viewModelScope.launch { try { val r = Net.api.payInit(mapOf("plan_id" to planId)); pendingRef = r.reference; open(r.url) } catch (e: Exception) { err(e.friendly()) } }
    fun verifyPending(done: (String) -> Unit) { val ref = pendingRef ?: return; viewModelScope.launch { try { val r = Net.api.payVerify(ref); if (r.status != "pending") pendingRef = null; refreshUser(); done(r.status) } catch (_: Exception) {} } }
    var slipMsg by mutableStateOf<String?>(null)
    fun saveSlip(name: String) = viewModelScope.launch { try { val r = Net.api.createTicket(TicketReq(name, ticketSel.map { SelReq(it.first.id, it.second.first.key, it.second.second.id) })); slipMsg = "Saved ticket #${r.id} at %.2fx (model odds)".format(r.odds); ticketSel.clear() } catch (e: Exception) { slipMsg = e.friendly() } }
}
