package com.nexapay.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal
import java.math.RoundingMode
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class User(val id:String, val name:String, val email:String, val balance:Long=0, val points:Int=0, val admin:Boolean=false, val active:Boolean=true, internal val salt:String="", internal val passwordHash:String="")
data class Tx(val id:String, val userId:String, val title:String, val amount:Long, val category:String, val date:String)
data class FriendRequest(
    val id: String,
    val senderId: String,
    val receiverId: String,
    val status: String = "PENDING"
)
data class Message(
    val id: String,
    val senderId: String,
    val receiverId: String,
    val content: String,
    val timestamp: String,
    val read: Boolean = false
)
data class PaymentMethod(
    val id: String,
    val userId: String,
    val kind: String,
    val label: String,
    val last4: String,
    val isDefault: Boolean = false
)
data class Goal(val id:String,val userId:String,val name:String,val target:Long,val saved:Long=0)
data class Subscription(val id:String,val userId:String,val name:String,val amount:Long,val nextDate:String)
data class Gift(val id:String,val senderId:String,val recipientId:String,val amount:Long,val message:String,val status:String="PENDING")
data class Split(val id:String,val creatorId:String,val recipientId:String,val title:String,val amount:Long,val status:String="PENDING")
data class Order(val id:String,val userId:String,val kind:String,val detail:String,val amount:Long,val date:String,val code:String)
private data class StoreState(
    val users: List<User>,
    val transactions: List<Tx> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val subscriptions: List<Subscription> = emptyList(),
    val gifts: List<Gift> = emptyList(),
    val splits: List<Split> = emptyList(),
    val orders: List<Order> = emptyList(),
    val session: String? = null,
    val friendRequests: List<FriendRequest> = emptyList(),
    val messages: List<Message> = emptyList(),
    val paymentMethods: List<PaymentMethod> = emptyList()
)

fun money(cents:Long):String = NumberFormat.getCurrencyInstance(Locale.US).format(BigDecimal.valueOf(cents,2))
fun parseMoney(text:String):Long? = try {
    val normalized=text.trim().replace("$", "")
    if(!normalized.matches(Regex("[0-9]{1,9}(\\.[0-9]{1,2})?"))) null
    else BigDecimal(normalized).movePointRight(2).longValueExact()
} catch (_:Exception) { null }
private fun uid()=UUID.randomUUID().toString()
private fun now()=LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
private fun newSalt():String = ByteArray(16).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it.toInt() and 255) }
private fun hash(password:String,salt:String):String {
    val bytes=salt.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    val key=PBEKeySpec(password.toCharArray(),bytes,120_000,256)
    return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(key).encoded.joinToString("") { "%02x".format(it.toInt() and 255) } } finally { key.clearPassword() }
}
private fun newUser(id:String,name:String,email:String,password:String,balance:Long=0,points:Int=0,admin:Boolean=false):User {
    val salt=newSalt(); return User(id,name,email,balance,points,admin,true,salt,hash(password,salt))
}
private fun tx(userId:String,title:String,amount:Long,category:String)=Tx(uid(),userId,title,amount,category,now())
private fun seed():StoreState {
    val alex=newUser("alex","Alex Morgan","alex@nexapay.demo","Demo1234",125_000,350)
    val sam=newUser("sam","Sam Lee","sam@nexapay.demo","Demo1234",25_000)
    val admin=newUser("admin","Administrator","admin@nexapay.demo","Demo1234",admin=true)
    return StoreState(listOf(alex,sam,admin),listOf(
        tx("alex","Opening credit",135_500,"Top up"),tx("alex","Mobile recharge",-2_500,"Mobile recharge"),tx("alex","Event ticket",-5_000,"Events"),tx("alex","Internet bill",-3_000,"Bills"),tx("sam","Opening credit",25_000,"Top up")
    ))
}

class AppStore private constructor(
    initial: StoreState,
    private val persist: (StoreState) -> Boolean,
    private val onTransaction: (Tx) -> Unit
) {
    constructor(
        context: Context,
        onTransaction: (Tx) -> Unit = {}
    ) : this(
        load(context),
        { save(context, it) },
        onTransaction
    )

    internal constructor(
        onTransaction: (Tx) -> Unit = {}
    ) : this(seed(), { true }, onTransaction)
    private var state by mutableStateOf(initial)
    val current:User? get()=state.users.firstOrNull { it.id==state.session && it.active }
    val users:List<User> get()=state.users
    val transactions:List<Tx> get()=state.transactions
    val goals:List<Goal> get()=state.goals
    val subscriptions:List<Subscription> get()=state.subscriptions
    val gifts:List<Gift> get()=state.gifts
    val splits:List<Split> get()=state.splits
    val orders:List<Order> get()=state.orders
    private fun commit(next: StoreState): String? {

        val previousCount = state.transactions.size

        if (!persist(next)) {
            return "Could not save changes. Try again."
        }

        state = next

        val newTransactions = next.transactions
            .drop(previousCount)
            .filter { it.userId == next.session }

        newTransactions.forEach { transaction ->
            runCatching {
                onTransaction(transaction)
            }
        }

        return null
    }
    private fun member():User? = current?.takeUnless { it.admin }
    private fun resolve(recipient:String):User? = users.firstOrNull { !it.admin && it.active && (it.email.equals(recipient.trim(),true)||it.id.equals(recipient.trim(),true)) }
    private fun validAmount(value:Long)=value in 1..1_000_000L
    private fun change(s:StoreState,id:String,delta:Long,pointDelta:Int=0):StoreState = s.copy(users=s.users.map { if(it.id==id) it.copy(balance=it.balance+delta,points=(it.points.toLong()+pointDelta).coerceIn(0,1_000_000_000).toInt()) else it })
    private fun log(s:StoreState,vararg entries:Tx)=s.copy(transactions=s.transactions+entries)
    fun login(email:String,password:String):String? {
        val account=users.firstOrNull { it.email.equals(email.trim(),true) } ?: return "Invalid email or password."
        if(!account.active)return "This account is suspended."
        if(password.length>128 || !MessageDigest.isEqual(hash(password,account.salt).toByteArray(),account.passwordHash.toByteArray()))return "Invalid email or password."
        return commit(state.copy(session=account.id))
    }
    fun register(name:String,email:String,password:String):String? {
        val n=name.trim(); val e=email.trim().lowercase(Locale.ROOT)
        if(n.length !in 2..70)return "Enter a name of 2–70 characters."
        if(e.length>120 || !e.matches(Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")))return "Enter a valid email address."
        if(password.length !in 8..128)return "Password must be 8–128 characters."
        if(users.any{it.email==e})return "An account with this email already exists."
        val u=newUser(uid(),n,e,password)
        return commit(state.copy(users=users+u,session=u.id))
    }
    fun logout(){ commit(state.copy(session=null)) }
    fun demo(admin:Boolean=false){ val id=if(admin) "admin" else "alex"; if(users.any{it.id==id&&it.active})commit(state.copy(session=id)) }
    fun topUp(
        amount: Long,
        paymentMethodId: String? = null
    ): String? {

        val u = member() ?: return "Sign in as a customer."

        if (!validAmount(amount)) {
            return "Enter $0.01–$10,000.00."
        }

        val method = if (paymentMethodId != null) {
            paymentMethods.firstOrNull {
                it.id == paymentMethodId
            } ?: return "Payment method not found."
        } else {
            null
        }

        val title = if (method != null) {
            "Wallet top-up • ${method.label} •••• ${method.last4}"
        } else {
            "Wallet top-up"
        }

        return commit(
            log(
                change(state, u.id, amount),
                tx(u.id, title, amount, "Top up")
            )
        )
    }
    fun transfer(recipient:String,amount:Long):String? {
        val u=member()?:return "Sign in as a customer."
        val r=resolve(recipient)?:return "Recipient not found or unavailable."
        if(r.id==u.id)return "You cannot transfer to yourself."
        if(!validAmount(amount))return "Enter a valid amount up to $10,000."
        if(u.balance<amount)return "Insufficient wallet balance."
        val next=change(change(state,u.id,-amount),r.id,amount)
        return commit(log(next,tx(u.id,"Sent to ${r.name}",-amount,"Transfer"),tx(r.id,"Received from ${u.name}",amount,"Transfer")))
    }
    fun purchase(kind:String,detail:String,amount:Long):String? {
        val u=member()?:return "Sign in as a customer."
        if(kind.isBlank()||detail.isBlank()||kind.length>100||detail.length>300)return "Select a service and enter its details."
        if(!validAmount(amount))return "Enter a valid payment amount."
        if(u.balance<amount)return "Insufficient wallet balance."
        val order=Order(uid(),u.id,kind,detail,amount,now(),"NX-"+uid().substring(0,8).uppercase(Locale.ROOT))
        val awarded=(amount/100).toInt()
        return commit(log(change(state,u.id,-amount,awarded).copy(orders=orders+order),tx(u.id,kind+": "+detail,-amount,kind)))
    }
    fun createGoal(name:String,target:Long):String? {
        val u=member()?:return "Sign in as a customer."
        if(name.trim().length !in 1..70 || target !in 1..100_000_000L)return "Enter a goal name and valid target (up to $1,000,000)."
        return commit(state.copy(goals=goals+Goal(uid(),u.id,name.trim(),target)))
    }
    fun contribute(goalId:String,amount:Long):String? {
        val u=member()?:return "Sign in as a customer."
        val g=goals.firstOrNull{it.id==goalId&&it.userId==u.id}?:return "Goal not found."
        if(!validAmount(amount)||amount>g.target-g.saved)return "Enter a valid amount within the remaining goal target."
        if(u.balance<amount)return "Insufficient wallet balance."
        return commit(log(change(state,u.id,-amount).copy(goals=goals.map{if(it.id==g.id)it.copy(saved=it.saved+amount)else it}),tx(u.id,"Saved for ${g.name}",-amount,"Savings")))
    }
    fun withdrawGoal(goalId:String):String? {
        val u=member()?:return "Sign in as a customer."
        val g=goals.firstOrNull{it.id==goalId&&it.userId==u.id}?:return "Goal not found."
        if(g.saved<=0)return "Nothing to withdraw."
        return commit(log(change(state,u.id,g.saved).copy(goals=goals.map{if(it.id==g.id)it.copy(saved=0)else it}),tx(u.id,"Savings returned: ${g.name}",g.saved,"Savings")))
    }
    fun createSubscription(name:String,amount:Long,nextDate:String):String? {
        val u=member()?:return "Sign in as a customer."
        if(name.trim().length !in 1..70||!validAmount(amount))return "Enter a subscription name and valid amount."
        val date=try{LocalDate.parse(nextDate)}catch(_:Exception){return "Use YYYY-MM-DD for the next payment date."}
        if(date.isBefore(LocalDate.now()))return "Choose today or a future date."
        return commit(state.copy(subscriptions=subscriptions+Subscription(uid(),u.id,name.trim(),amount,date.toString())))
    }
    fun paySubscription(id:String):String? {
        val u=member()?:return "Sign in as a customer."
        val sub=subscriptions.firstOrNull{it.id==id&&it.userId==u.id}?:return "Subscription not found."
        if(u.balance<sub.amount)return "Insufficient wallet balance."
        val next=LocalDate.parse(sub.nextDate).plusMonths(1).toString()
        return commit(log(change(state,u.id,-sub.amount).copy(subscriptions=subscriptions.map{if(it.id==id)it.copy(nextDate=next)else it}),tx(u.id,"Subscription: ${sub.name}",-sub.amount,"Subscriptions")))
    }
    fun removeSubscription(id:String):String? {
        val u=member()?:return "Sign in as a customer."
        if(subscriptions.none{it.id==id&&it.userId==u.id})return "Subscription not found."
        return commit(state.copy(subscriptions=subscriptions.filterNot{it.id==id}))
    }
    fun sendGift(recipient:String,amount:Long,message:String):String? {
        val u=member()?:return "Sign in as a customer."
        val r=resolve(recipient)?:return "Recipient not found or unavailable."
        if(r.id==u.id)return "Choose another recipient."
        if(!validAmount(amount)||message.length>200)return "Enter a valid amount and message (up to 200 characters)."
        if(u.balance<amount)return "Insufficient wallet balance."
        val gift=Gift(uid(),u.id,r.id,amount,message.trim())
        return commit(log(change(state,u.id,-amount).copy(gifts=gifts+gift),tx(u.id,"Gift reserved for ${r.name}",-amount,"Gift envelopes")))
    }
    fun claimGift(id:String):String? {
        val u=member()?:return "Sign in as a customer."
        val g=gifts.firstOrNull{it.id==id&&it.recipientId==u.id}?:return "Gift not found."
        if(g.status!="PENDING")return "This gift is no longer available."
        return commit(log(change(state,u.id,g.amount).copy(gifts=gifts.map{if(it.id==id)it.copy(status="CLAIMED")else it}),tx(u.id,"Gift envelope claimed",g.amount,"Gift envelopes")))
    }
    fun cancelGift(id:String):String? {
        val u=member()?:return "Sign in as a customer."
        val g=gifts.firstOrNull{it.id==id&&it.senderId==u.id}?:return "Gift not found."
        if(g.status!="PENDING")return "Only unclaimed gifts can be cancelled."
        return commit(log(change(state,u.id,g.amount).copy(gifts=gifts.map{if(it.id==id)it.copy(status="CANCELLED")else it}),tx(u.id,"Gift envelope refunded",g.amount,"Gift envelopes")))
    }
    fun createSplit(title:String,recipientEmails:List<String>,total:Long):String? {
        val u=member()?:return "Sign in as a customer."
        if(title.trim().length !in 1..100||!validAmount(total))return "Enter a title and valid total."
        if(recipientEmails.size !in 1..10)return "Choose 1–10 other participants."
        val recipients=recipientEmails.map{resolve(it)?:return "Participant not found: $it"}
        if(recipients.any{it.id==u.id}||recipients.map{it.id}.distinct().size!=recipients.size)return "Choose distinct participants other than yourself."
        val count=recipients.size+1
        if(total<count)return "The total is too small to divide."
        val base=total/count; val rem=total%count
        val requests=recipients.mapIndexed{i,r->Split(uid(),u.id,r.id,title.trim(),base+if(i+1<rem)1 else 0)}
        return commit(state.copy(splits=splits+requests))
    }
    fun paySplit(id:String):String? {
        val u=member()?:return "Sign in as a customer."
        val s=splits.firstOrNull{it.id==id&&it.recipientId==u.id}?:return "Request not found."
        if(s.status!="PENDING")return "This request is already paid."
        val r=users.firstOrNull{it.id==s.creatorId&&it.active&&!it.admin}?:return "Request creator is unavailable."
        if(u.balance<s.amount)return "Insufficient wallet balance."
        return commit(log(change(change(state,u.id,-s.amount),r.id,s.amount).copy(splits=splits.map{if(it.id==id)it.copy(status="PAID")else it}),tx(u.id,"Split: ${s.title}",-s.amount,"Split bill"),tx(r.id,"Split received: ${s.title}",s.amount,"Split bill")))
    }
    fun redeem(points:Int):String? {
        val u=member()?:return "Sign in as a customer."
        if(points<100||points%100!=0||points>u.points)return "Redeem multiples of 100 available points."
        return commit(log(change(state,u.id,points.toLong(),-points),tx(u.id,"Virtual reward cashback",points.toLong(),"Rewards")))
    }
    fun setUserActive(id:String,active:Boolean):String? {
        if(current?.admin!=true)return "Administrator access required."
        val user=users.firstOrNull{it.id==id&&!it.admin}?:return "Customer not found."
        return commit(state.copy(users=users.map{if(it.id==user.id)it.copy(active=active)else it}))
    }

    val friendRequests: List<FriendRequest>
        get() {
            val me = member() ?: return emptyList()

            return state.friendRequests.filter {
                it.senderId == me.id || it.receiverId == me.id
            }
        }

    val friends: List<User>
        get() {
            val me = member() ?: return emptyList()

            val friendIds = friendRequests
                .filter { it.status == "ACCEPTED" }
                .map {
                    if (it.senderId == me.id) {
                        it.receiverId
                    } else {
                        it.senderId
                    }
                }
                .toSet()

            return users.filter {
                it.id in friendIds && it.active && !it.admin
            }
        }

    private fun connects(
        request: FriendRequest,
        first: String,
        second: String
    ): Boolean {
        return (request.senderId == first &&
                request.receiverId == second) ||
                (request.senderId == second &&
                        request.receiverId == first)
    }

    fun sendFriendRequest(email: String): String? {

        val me = member() ?: return "Sign in as a customer."
        val target = resolve(email) ?: return "User not found."

        if (target.id == me.id) {
            return "You cannot add yourself."
        }

        val existing = state.friendRequests.firstOrNull {
            connects(it, me.id, target.id)
        }

        if (existing != null) {
            return if (existing.status == "ACCEPTED") {
                "You are already friends."
            } else {
                "A friend request already exists."
            }
        }

        val request = FriendRequest(
            id = uid(),
            senderId = me.id,
            receiverId = target.id
        )

        return commit(
            state.copy(
                friendRequests = state.friendRequests + request
            )
        )
    }

    fun respondFriendRequest(
        requestId: String,
        accept: Boolean
    ): String? {

        val me = member() ?: return "Sign in as a customer."

        val request = state.friendRequests.firstOrNull {
            it.id == requestId &&
                    it.receiverId == me.id &&
                    it.status == "PENDING"
        } ?: return "Request not found."

        if (accept && users.none {
                it.id == request.senderId && it.active && !it.admin
            }) {
            return "User is unavailable."
        }

        val updated = if (accept) {
            state.friendRequests.map {
                if (it.id == requestId) {
                    it.copy(status = "ACCEPTED")
                } else {
                    it
                }
            }
        } else {
            state.friendRequests.filterNot {
                it.id == requestId
            }
        }

        return commit(
            state.copy(friendRequests = updated)
        )
    }

    fun cancelFriendRequest(requestId: String): String? {

        val me = member() ?: return "Sign in as a customer."

        val request = state.friendRequests.firstOrNull {
            it.id == requestId &&
                    it.senderId == me.id &&
                    it.status == "PENDING"
        } ?: return "Request not found."

        return commit(
            state.copy(
                friendRequests = state.friendRequests.filterNot {
                    it.id == request.id
                }
            )
        )
    }

    fun removeFriend(friendId: String): String? {

        val me = member() ?: return "Sign in as a customer."

        val friendship = state.friendRequests.firstOrNull {
            connects(it, me.id, friendId) &&
                    it.status == "ACCEPTED"
        } ?: return "Friendship not found."

        return commit(
            state.copy(
                friendRequests = state.friendRequests.filterNot {
                    it.id == friendship.id
                }
            )
        )
    }


    val pendingFriendRequestCount: Int
        get() {
            val me = member() ?: return 0

            return friendRequests.count {
                it.receiverId == me.id &&
                        it.status == "PENDING"
            }
        }

    val unreadMessageCount: Int
        get() {
            val me = member() ?: return 0
            val friendIds = friends.map { it.id }.toSet()

            return state.messages.count {
                it.receiverId == me.id &&
                        it.senderId in friendIds &&
                        !it.read
            }
        }

    fun messagesWith(friendId: String): List<Message> {

        val me = member() ?: return emptyList()

        if (friends.none { it.id == friendId }) {
            return emptyList()
        }

        return state.messages.filter {
            (it.senderId == me.id &&
                    it.receiverId == friendId) ||
                    (it.senderId == friendId &&
                            it.receiverId == me.id)
        }
    }

    fun sendMessage(
        friendId: String,
        content: String
    ): String? {

        val me = member() ?: return "Sign in first."
        val text = content.trim()

        if (friends.none { it.id == friendId }) {
            return "You can only message friends."
        }

        if (text.isEmpty() || text.length > 500) {
            return "Enter a message of 1-500 characters."
        }

        val message = Message(
            id = uid(),
            senderId = me.id,
            receiverId = friendId,
            content = text,
            timestamp = now()
        )

        return commit(
            state.copy(
                messages = state.messages + message
            )
        )
    }

    fun markConversationRead(friendId: String): String? {

        val me = member() ?: return "Sign in first."

        if (friends.none { it.id == friendId }) {
            return "Friend not found."
        }

        val updated = state.messages.map {
            if (it.senderId == friendId &&
                it.receiverId == me.id &&
                !it.read
            ) {
                it.copy(read = true)
            } else {
                it
            }
        }

        if (updated == state.messages) return null

        return commit(
            state.copy(messages = updated)
        )
    }

    val paymentMethods: List<PaymentMethod>
        get() {
            val me = member() ?: return emptyList()

            return state.paymentMethods.filter {
                it.userId == me.id
            }
        }

    fun addPaymentMethod(kind: String): String? {

        val me = member() ?: return "Sign in as a customer."

        if (kind !in listOf("CARD", "BANK")) {
            return "Invalid payment method."
        }

        if (paymentMethods.size >= 10) {
            return "You can save up to 10 payment methods."
        }

        val method = PaymentMethod(
            id = uid(),
            userId = me.id,
            kind = kind,
            label = if (kind == "CARD") {
                "Nexa Debit"
            } else {
                "NexaBank"
            },
            last4 = kotlin.random.Random
                .nextInt(1000, 10000).toString(),
            isDefault = paymentMethods.isEmpty()
        )

        return commit(
            state.copy(
                paymentMethods = state.paymentMethods + method
            )
        )
    }

    fun setDefaultPaymentMethod(id: String): String? {

        val me = member() ?: return "Sign in as a customer."

        if (paymentMethods.none { it.id == id }) {
            return "Payment method not found."
        }

        val updated = state.paymentMethods.map {
            if (it.userId == me.id) {
                it.copy(isDefault = it.id == id)
            } else {
                it
            }
        }

        return commit(
            state.copy(paymentMethods = updated)
        )
    }

    fun removePaymentMethod(id: String): String? {

        val me = member() ?: return "Sign in as a customer."

        val method = paymentMethods.firstOrNull {
            it.id == id
        } ?: return "Payment method not found."

        var remaining = state.paymentMethods.filterNot {
            it.id == method.id
        }

        if (method.isDefault) {

            val newDefault = remaining.firstOrNull {
                it.userId == me.id
            }

            if (newDefault != null) {
                remaining = remaining.map {
                    if (it.userId == me.id) {
                        it.copy(isDefault = it.id == newDefault.id)
                    } else {
                        it
                    }
                }
            }
        }

        return commit(
            state.copy(paymentMethods = remaining)
        )
    }
}

private const val PREFS="nexapay_offline_v1"
private fun json(vararg pairs:Pair<String,Any?>):JSONObject=JSONObject().apply{pairs.forEach{(k,v)->put(k,v?:JSONObject.NULL)}}
private fun <T> array(list:List<T>,encode:(T)->JSONObject):JSONArray=JSONArray().apply{list.forEach{put(encode(it))}}
private fun <T> JSONObject.list(name:String,decode:(JSONObject)->T):List<T> { val a=optJSONArray(name)?:JSONArray(); return (0 until a.length()).map{decode(a.getJSONObject(it))} }
private fun encode(s:StoreState)=json(
    "friendRequests" to array(s.friendRequests) {
        json(
            "id" to it.id,
            "senderId" to it.senderId,
            "receiverId" to it.receiverId,
            "status" to it.status
        )
    },
    "messages" to array(s.messages) {
        json(
            "id" to it.id,
            "senderId" to it.senderId,
            "receiverId" to it.receiverId,
            "content" to it.content,
            "timestamp" to it.timestamp,
            "read" to it.read
        )
    },
    "paymentMethods" to array(s.paymentMethods) {
        json(
            "id" to it.id,
            "userId" to it.userId,
            "kind" to it.kind,
            "label" to it.label,
            "last4" to it.last4,
            "isDefault" to it.isDefault
        )
    },
    "session" to s.session,
    "users" to array(s.users){json("id" to it.id,"name" to it.name,"email" to it.email,"balance" to it.balance,"points" to it.points,"admin" to it.admin,"active" to it.active,"salt" to it.salt,"passwordHash" to it.passwordHash)},
    "transactions" to array(s.transactions){json("id" to it.id,"userId" to it.userId,"title" to it.title,"amount" to it.amount,"category" to it.category,"date" to it.date)},
    "goals" to array(s.goals){json("id" to it.id,"userId" to it.userId,"name" to it.name,"target" to it.target,"saved" to it.saved)},
    "subscriptions" to array(s.subscriptions){json("id" to it.id,"userId" to it.userId,"name" to it.name,"amount" to it.amount,"nextDate" to it.nextDate)},
    "gifts" to array(s.gifts){json("id" to it.id,"senderId" to it.senderId,"recipientId" to it.recipientId,"amount" to it.amount,"message" to it.message,"status" to it.status)},
    "splits" to array(s.splits){json("id" to it.id,"creatorId" to it.creatorId,"recipientId" to it.recipientId,"title" to it.title,"amount" to it.amount,"status" to it.status)},
    "orders" to array(s.orders){json("id" to it.id,"userId" to it.userId,"kind" to it.kind,"detail" to it.detail,"amount" to it.amount,"date" to it.date,"code" to it.code)}
)
private fun decode(j:JSONObject)=StoreState(
    users=j.list("users"){User(it.getString("id"),it.getString("name"),it.getString("email"),it.getLong("balance"),it.getInt("points"),it.getBoolean("admin"),it.optBoolean("active",true),it.getString("salt"),it.getString("passwordHash"))},
    transactions=j.list("transactions"){Tx(it.getString("id"),it.getString("userId"),it.getString("title"),it.getLong("amount"),it.getString("category"),it.getString("date"))},
    goals=j.list("goals"){Goal(it.getString("id"),it.getString("userId"),it.getString("name"),it.getLong("target"),it.getLong("saved"))},
    subscriptions=j.list("subscriptions"){Subscription(it.getString("id"),it.getString("userId"),it.getString("name"),it.getLong("amount"),it.getString("nextDate"))},
    gifts=j.list("gifts"){Gift(it.getString("id"),it.getString("senderId"),it.getString("recipientId"),it.getLong("amount"),it.getString("message"),it.getString("status"))},
    splits=j.list("splits"){Split(it.getString("id"),it.getString("creatorId"),it.getString("recipientId"),it.getString("title"),it.getLong("amount"),it.getString("status"))},
    orders=j.list("orders"){Order(it.getString("id"),it.getString("userId"),it.getString("kind"),it.getString("detail"),it.getLong("amount"),it.getString("date"),it.getString("code"))},
    friendRequests = j.list("friendRequests") {
        FriendRequest(
            id = it.getString("id"),
            senderId = it.getString("senderId"),
            receiverId = it.getString("receiverId"),
            status = it.getString("status")
        )
    },
    messages = j.list("messages") {
        Message(
            id = it.getString("id"),
            senderId = it.getString("senderId"),
            receiverId = it.getString("receiverId"),
            content = it.getString("content"),
            timestamp = it.getString("timestamp"),
            read = it.optBoolean("read", false)
        )
    },
    paymentMethods = j.list("paymentMethods") {
        PaymentMethod(
            id = it.getString("id"),
            userId = it.getString("userId"),
            kind = it.getString("kind"),
            label = it.getString("label"),
            last4 = it.getString("last4"),
            isDefault = it.optBoolean("isDefault", false)
        )
    },
    session=if(j.isNull("session"))null else j.getString("session")
)
private fun load(context:Context):StoreState {
    val prefs=context.applicationContext.getSharedPreferences(PREFS,Context.MODE_PRIVATE)
    val saved=prefs.getString("state",null)
    if(saved!=null) { try{return decode(JSONObject(saved))}catch(_:Exception){throw IllegalStateException("Local demo data is unreadable. Clear app storage to reset.")} }
    return seed().also{prefs.edit().putString("state",encode(it).toString()).commit()}
}
private fun save(context:Context,s:StoreState):Boolean = try{context.applicationContext.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().putString("state",encode(s).toString()).commit()}catch(_:Exception){false}
