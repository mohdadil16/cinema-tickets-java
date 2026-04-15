package uk.gov.dwp.uc.pairtest;

import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.paymentgateway.TicketPaymentServiceImpl;
import thirdparty.seatbooking.SeatReservationService;
import thirdparty.seatbooking.SeatReservationServiceImpl;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

public class TicketServiceImpl implements TicketService {
    /**
     * Should only have private methods other than the one below.
     */
    //  Constant String for ADULT
    private static final String ADULT = "ADULT";
    //  Constant String for CHILD
    private static final String CHIlD = "CHILD";
    //  ADULT ticket price
    private static final int ADULT_TICKET_PRICE = 25;
    //  CHILD ticket price
    private static final int CHILD_TICKET_PRICE = 15;

    //    Payment Service to make payments, created now using new, can be later injected as dependency
    private TicketPaymentService ticketPaymentService;
    //    Seat reservation service to reserve seats, created now using new can be later injected as dependency
    private SeatReservationService seatReservationService;

    public TicketServiceImpl(TicketPaymentService ticketPaymentService, SeatReservationService seatReservationService) {
        this.ticketPaymentService = ticketPaymentService;
        this.seatReservationService = seatReservationService;
    }


    @Override
    public void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests) throws InvalidPurchaseException {
//        validate account Id
        validateAccountId(accountId);
//        validate ticke type requests
        validateTicketTypeRequest(ticketTypeRequests);
        int totalNoOfTickets = 0;
        int totalSeatsToAllocate = 0;
        int totalAmountToPay = 0;
//        flag to check ADULT is accompanied by child
        boolean noAdultPresent = true;
        for (TicketTypeRequest ticketTypeRequest : ticketTypeRequests) {
            validateTicketTypeRequest(ticketTypeRequest);
            totalNoOfTickets += ticketTypeRequest.getNoOfTickets();
            validateTicketCount(totalNoOfTickets);
            if (ticketTypeRequest.getTicketType().name().equalsIgnoreCase(ADULT)) {
                noAdultPresent = false;
                totalSeatsToAllocate += ticketTypeRequest.getNoOfTickets();
                totalAmountToPay += ADULT_TICKET_PRICE * ticketTypeRequest.getNoOfTickets();
            }
            if (ticketTypeRequest.getTicketType().name().equalsIgnoreCase(CHIlD)) {
                totalSeatsToAllocate += ticketTypeRequest.getNoOfTickets();
                totalAmountToPay += CHILD_TICKET_PRICE * ticketTypeRequest.getNoOfTickets();
            }
        }
        if (noAdultPresent) {
            throw new InvalidPurchaseException("Child and Infant tickets cannot be purchased without purchasing an Adult ticket.");
        }
        ticketPaymentService.makePayment(accountId, totalAmountToPay);
        seatReservationService.reserveSeat(accountId, totalSeatsToAllocate);


    }

    private void validateTicketTypeRequest(TicketTypeRequest... ticketTypeRequests) {
//        check for null and size
        if (ticketTypeRequests == null) {
            throw new InvalidPurchaseException("NULL POINTER, no ticketTypeRequests present.");
        } else if (ticketTypeRequests.length == 0) {
            throw new InvalidPurchaseException("0, no ticketTypeRequests present.");
        }

    }

    private void validateAccountId(Long accountId) {
//        if account id is less than 0 invalid id
        if (accountId == null || accountId <= 0) {
            throw new InvalidPurchaseException("Ticket ID must be greater than 0 and non null.");
        }

    }

    private void validateTicketCount(int totalNoOfTickets) {
//        tickets should be under 25
        if (totalNoOfTickets > 25) {
            throw new InvalidPurchaseException("Maximum of 25 tickets that can be purchased at a time.");
        }

    }

    private void validateTicketTypeRequest(TicketTypeRequest TicketTypeRequest) {
        if (TicketTypeRequest == null) {
            throw new InvalidPurchaseException("Invalid TicketTypeRequest present: NULL POINTER.");
        }
//         this is an extra constraint not present in the requirement but since the total limit is 25,
//         it is assumed that max infants can be also be 25,if the request is for type Infant,
//         this is to make the code fail fast,
//         as we don't have to iterate and calculate total Tickets and then throw exception,
//         instead we can throw at the boundary of such request
        if (TicketTypeRequest.getNoOfTickets() < 1 || TicketTypeRequest.getNoOfTickets() > 25) {
            throw new InvalidPurchaseException("Number of tickets must be in range 1-25.");
        }

    }

}
