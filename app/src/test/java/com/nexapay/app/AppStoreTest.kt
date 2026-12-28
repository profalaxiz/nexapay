package com.nexapay.app

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class AppStoreTest {
    @Test fun amountParserRejectsInvalidValues() {
        assertEquals(1234L, parseMoney("12.34"))
        assertEquals(100L, parseMoney("1"))
        assertNull(parseMoney("-1")); assertNull(parseMoney("1.001")); assertNull(parseMoney("NaN")); assertNull(parseMoney("1e4"))
    }
    @Test fun topUpAndTransferConserveUserBalancesAndRejectInvalidRequests() {
        val s=AppStore();s.demo(); val start=s.current!!.balance
        assertNull(s.topUp(1000)); assertEquals(start+1000,s.current!!.balance)
        val total=s.users.sumOf{it.balance}
        assertNull(s.transfer("sam@nexapay.demo",500))
        assertEquals(total,s.users.sumOf{it.balance})
        assertEquals(start+500,s.current!!.balance)
        assertNotNull(s.transfer("alex@nexapay.demo",1))
        assertNotNull(s.transfer("sam@nexapay.demo",999999))
        assertNotNull(s.topUp(-100))
    }
    @Test fun registrationAndPasswordLogin() {
        val s=AppStore();assertNotNull(s.login("alex@nexapay.demo","wrong"))
        assertNull(s.register("Test User","test@example.com","Example123"))
        assertEquals(0L,s.current!!.balance);s.logout()
        assertNull(s.login("test@example.com","Example123"));assertEquals("Test User",s.current!!.name)
        assertNotNull(s.register("Duplicate","test@example.com","Example123"))
    }
    @Test fun savingsCanBeReturnedWithoutCreatingCredits() {
        val s=AppStore();s.demo();val start=s.current!!.balance
        assertNull(s.createGoal("Laptop",10000));val id=s.goals.last().id
        assertNull(s.contribute(id,5000));assertEquals(start-5000,s.current!!.balance)
        assertNotNull(s.contribute(id,6000));assertNull(s.withdrawGoal(id));assertEquals(start,s.current!!.balance)
        assertNotNull(s.withdrawGoal(id))
    }
    @Test fun giftCanBeClaimedOnlyOnce() {
        val s=AppStore();s.demo();val total=s.users.sumOf{it.balance}
        assertNull(s.sendGift("sam@nexapay.demo",250,"Enjoy"));val id=s.gifts.last().id
        assertEquals(total-250,s.users.sumOf{it.balance});assertNotNull(s.claimGift(id))
        s.logout();assertNull(s.login("sam@nexapay.demo","Demo1234"));assertNull(s.claimGift(id))
        assertEquals(total,s.users.sumOf{it.balance});assertNotNull(s.claimGift(id))
    }
    @Test fun splitPaymentConservesCreditsAndIsSingleUse() {
        val s=AppStore();s.demo();val total=s.users.sumOf{it.balance}
        assertNull(s.createSplit("Lunch",listOf("sam@nexapay.demo"),1001)); val req=s.splits.last()
        assertEquals(500L,req.amount);assertNotNull(s.paySplit(req.id));s.logout()
        assertNull(s.login("sam@nexapay.demo","Demo1234"));assertNull(s.paySplit(req.id));assertNotNull(s.paySplit(req.id))
        assertEquals(total,s.users.sumOf{it.balance})
    }
    @Test fun servicePurchaseAndRewardsAndSubscription() {
        val s=AppStore();s.demo(); val start=s.current!!.balance; val points=s.current!!.points
        assertNull(s.purchase("Events","Sample ticket",2000));assertEquals(start-2000,s.current!!.balance)
        assertEquals(points+20,s.current!!.points);assertTrue(s.orders.last().code.startsWith("NX-"))
        assertNull(s.redeem(100));assertEquals(start-1900,s.current!!.balance)
        assertNull(s.createSubscription("Music",1000,LocalDate.now().toString()));val id=s.subscriptions.last().id
        assertNull(s.paySubscription(id));assertEquals(start-2900,s.current!!.balance)
        assertEquals(LocalDate.now().plusMonths(1).toString(),s.subscriptions.last().nextDate)
    }
    @Test fun administrativePermissionsAndSuspension() {
        val s=AppStore();s.demo();assertNotNull(s.setUserActive("sam",false))
        s.demo(true);assertNull(s.setUserActive("sam",false));assertNotNull(s.topUp(1000));s.logout()
        assertNotNull(s.login("sam@nexapay.demo","Demo1234"));s.demo(true);assertNull(s.setUserActive("sam",true));s.logout()
        assertNull(s.login("sam@nexapay.demo","Demo1234"))
    }

    @Test
    fun friendshipLifecycle() {
        val s = AppStore()
        s.demo()

        val originalBalance = s.current!!.balance

        assertNotNull(
            s.sendFriendRequest("alex@nexapay.demo")
        )

        assertNull(
            s.sendFriendRequest("sam@nexapay.demo")
        )

        assertNotNull(
            s.sendFriendRequest("sam@nexapay.demo")
        )

        val request = s.friendRequests.single()

        assertNotNull(
            s.respondFriendRequest(request.id, true)
        )

        s.logout()

        assertNull(
            s.login("sam@nexapay.demo", "Demo1234")
        )

        assertNull(
            s.respondFriendRequest(request.id, true)
        )

        assertEquals("alex", s.friends.single().id)

        s.demo()

        assertEquals("sam", s.friends.single().id)
        assertEquals(originalBalance, s.current!!.balance)

        assertNull(s.removeFriend("sam"))
        assertTrue(s.friends.isEmpty())
    }
    @Test
    fun privateMessagingAndReadStatus() {

        val s = AppStore()
        s.demo()

        assertNotNull(
            s.sendMessage("sam", "Hello")
        )

        assertNull(
            s.sendFriendRequest("sam@nexapay.demo")
        )

        val request = s.friendRequests.single()

        s.logout()
        assertNull(
            s.login("sam@nexapay.demo", "Demo1234")
        )

        assertEquals(1, s.pendingFriendRequestCount)
        assertNull(s.respondFriendRequest(request.id, true))
        assertEquals(0, s.pendingFriendRequestCount)

        s.demo()

        assertNull(
            s.sendMessage("sam", "Hello Sam!")
        )

        s.logout()
        assertNull(
            s.login("sam@nexapay.demo", "Demo1234")
        )

        assertEquals(1, s.unreadMessageCount)

        assertEquals(
            "Hello Sam!",
            s.messagesWith("alex").single().content
        )

        assertNull(s.markConversationRead("alex"))
        assertEquals(0, s.unreadMessageCount)

        assertNull(s.sendMessage("alex", "Hello Alex!"))

        s.demo()

        assertEquals(2, s.messagesWith("sam").size)
        assertEquals(1, s.unreadMessageCount)
    }
    @Test
    fun paymentMethodManagement() {

        val s = AppStore()
        s.demo()

        assertNull(s.addPaymentMethod("CARD"))
        assertNull(s.addPaymentMethod("BANK"))

        assertEquals(2, s.paymentMethods.size)

        val card = s.paymentMethods.first {
            it.kind == "CARD"
        }

        val bank = s.paymentMethods.first {
            it.kind == "BANK"
        }

        assertTrue(card.isDefault)

        assertNull(
            s.setDefaultPaymentMethod(bank.id)
        )

        assertEquals(
            bank.id,
            s.paymentMethods.single { it.isDefault }.id
        )

        val balance = s.current!!.balance

        assertNull(s.topUp(1000, bank.id))
        assertEquals(balance + 1000, s.current!!.balance)

        assertNull(s.removePaymentMethod(bank.id))

        assertTrue(
            s.paymentMethods.single().isDefault
        )

        s.logout()
        assertNull(
            s.login("sam@nexapay.demo", "Demo1234")
        )

        assertTrue(s.paymentMethods.isEmpty())
        assertNotNull(s.topUp(1000, card.id))
    }
}
