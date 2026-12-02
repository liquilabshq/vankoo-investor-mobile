package com.liquilabs.vankoo.investor.investment.infrastructure

import com.liquilabs.vankoo.investor.investment.domain.model.PartitionStatus
import com.liquilabs.vankoo.investor.investment.domain.model.PositionState
import com.liquilabs.vankoo.investor.investment.infrastructure.dto.InvestorAuctionDto
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class PortfolioMappersTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun readsTheInvestorListWithTheCallersOwnInvestments() {
        val body = """
            [{
              "auctionId": "a-1", "invoiceId": "i-1", "mypeId": "m-1", "status": "FUNDING",
              "riskGrade": "B", "invoiceAmount": 10000.00, "currentFunding": 1500.00,
              "currency": "PEN", "payerRuc": "20123456789", "payerName": "Constructora Lima SAC",
              "dueDate": "2026-12-30", "greenCertified": false,
              "myInvestments": [{
                "partitionId": "p-1", "auctionId": "a-1", "investorId": "u-1",
                "amount": 1150.00, "currency": "PEN", "participationPct": 11.5,
                "expectedMaturityAmount": 1293.75, "expectedGrossProfit": 143.75,
                "returnRatePct": 12.5, "status": "ACTIVE", "purchasedAt": "2026-11-20T15:00:00Z"
              }]
            }]
        """.trimIndent()

        val portfolio = json.decodeFromString<List<InvestorAuctionDto>>(body).toPortfolio()

        val position = portfolio.positions.single()
        assertEquals("Constructora Lima SAC", position.payerName)
        assertEquals(115_000L, position.invested.amountMinor)
        assertEquals(129_375L, position.expectedReturn.amountMinor)
        assertEquals(PositionState.Funding, position.state)
        assertEquals(1, portfolio.count)
    }

    @Test
    fun anAuctionWithoutMyInvestmentsAddsNoPosition() {
        val portfolio = listOf(
            InvestorAuctionDto("a", "FUNDING", "Pagador", "2026-12-30", "PEN"),
        ).toPortfolio()

        assertEquals(0, portfolio.positions.size)
    }

    @Test
    fun thePartitionDecidesBeforeTheAuction() {
        assertEquals(PositionState.Collected, positionState(PartitionStatus.Paid, "CLOSED"))
        assertEquals(PositionState.Defaulted, positionState(PartitionStatus.Defaulted, "CLOSED"))
        assertEquals(PositionState.Cancelled, positionState(PartitionStatus.Cancelled, "FUNDING"))
    }

    @Test
    fun anActiveShareIsSplitByWhetherTheAuctionStillTakesMoney() {
        assertEquals(PositionState.Funding, positionState(PartitionStatus.Active, "PUBLISHED"))
        assertEquals(PositionState.Funding, positionState(PartitionStatus.Active, "FUNDING"))
        assertEquals(PositionState.AwaitingPayment, positionState(PartitionStatus.Active, "FULLY_FUNDED"))
        assertEquals(PositionState.AwaitingPayment, positionState(PartitionStatus.Active, "CLOSED"))
        assertEquals(PositionState.Cancelled, positionState(PartitionStatus.Active, "EXPIRED"))
        assertEquals(PositionState.AwaitingPayment, positionState(PartitionStatus.Unknown, "SOMETHING_NEW"))
    }
}
