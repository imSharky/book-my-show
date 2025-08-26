package com.scaler.bookmyshow.services;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.scaler.bookmyshow.exceptions.ShowSeatNotAvailableException;
import com.scaler.bookmyshow.models.ShowSeat;
import com.scaler.bookmyshow.models.ShowSeatState;
import com.scaler.bookmyshow.models.Ticket;
import com.scaler.bookmyshow.models.TicketStatus;
import com.scaler.bookmyshow.repositories.ShowRepository;
import com.scaler.bookmyshow.repositories.ShowSeatRepository;
import com.scaler.bookmyshow.repositories.UserRepository;

@Service
public class TicketService {
	private ShowSeatRepository showSeatRepository;
	private UserRepository userRepository;
	private ShowRepository showRepository;

	@Autowired
	public TicketService(ShowSeatRepository showSeatRepository, UserRepository userRepository, ShowRepository showRepository) {
		this.showSeatRepository = showSeatRepository;
		this.userRepository = userRepository;
		this.showRepository = showRepository;
	}

	@Transactional(isolation = Isolation.SERIALIZABLE)
	public Ticket bookTicket(Long showId, List<Long> showSeatIds, Long userId) throws ShowSeatNotAvailableException {
		// Fetch given ShowSeats
		List<ShowSeat> showSeats = showSeatRepository.findByIdIn(showSeatIds);

		// Check if each of them are available
		for (ShowSeat showSeat : showSeats) {
			if (showSeat.getState() != ShowSeatState.AVAILABLE) {
				throw new ShowSeatNotAvailableException("ShowSeat ID: " + showSeat.getId() + " not available.");
			}
		}

		// Update status to locked
		for (ShowSeat showSeat : showSeats) {
			showSeat.setState(ShowSeatState.LOCKED);
			showSeatRepository.save(showSeat);
		}

		// Return the Ticket object
		Ticket ticket = new Ticket();
		ticket.setTicketStatus(TicketStatus.PENDING);
		ticket.setBookedBy(userRepository.findById(userId)
										 .orElseThrow(() -> new RuntimeException("User not found with id: " + userId)));
		ticket.setShow(showRepository.findById(showId)
									 .orElseThrow(() -> new RuntimeException("Show not found with id: " + showId)));
		ticket.setShowSeats(showSeats);
		ticket.setTimeOfBooking(new Date());
		return ticket;
	}
}