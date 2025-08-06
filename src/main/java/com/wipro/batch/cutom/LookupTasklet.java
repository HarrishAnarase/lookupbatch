package com.wipro.batch.cutom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobParameter;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import com.wipro.batch.data.BankDetails;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import static com.wipro.batch.constants.GeniricConstants.*;

public class LookupTasklet implements Tasklet {

	private static final Logger log = LoggerFactory.getLogger(LookupTasklet.class);

	private final NamedParameterJdbcTemplate rdsNamedParameterJdbcTemplate;
	private EDPBankLookupService edpBankLookupService;

	public LookupTasklet(NamedParameterJdbcTemplate rdsNamedParameterJdbcTemplate) {
		this.rdsNamedParameterJdbcTemplate = rdsNamedParameterJdbcTemplate;
	}

	public void setEdpBankLookupService(EDPBankLookupService edpBankLookupService) {
		this.edpBankLookupService = edpBankLookupService;
	}

	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		log.info("Inside EDPBankLookupTasklet >> execute >> START");
		try {
			Map<String, Object> jobParameters = chunkContext.getStepContext().getJobParameters();
			processBankDetails(jobParameters);
		} catch (Exception e) {
			log.error("Exception in EDPBankLookupTasklet >> execute method:", e);
			throw e;
		}
		log.info("Inside EDPBankLookupTasklet >> execute >> END");
		return RepeatStatus.FINISHED;
	}

	private void processBankDetails(Map<String, Object> jobParameters) {
		Map<String, String> configMap = new HashMap<>();
		Random random = new Random();
		String svcReqId = String.valueOf(1000 + random.nextInt(9000));

		log.info("Inside BankBatchTasklet >> processBankDetails >> svcReqId: {}", svcReqId);

		long svcReq = Long.parseLong(svcReqId == null ? "0" : svcReqId);
		String svcRqIdUpdated = String.format("%s%08d",
				LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")), svcReq);

		String rqId = getUuid();
		EDPBankDetailsRequestDto requestDto = mapEdpDetailsRequestDto(configMap, svcRqIdUpdated, rqId);

		EDPBankDetailsResponseDto responseDto = edpBankLookupService.getBankDetails(requestDto);

		getBankDetails(jobParameters, responseDto);
	}

	private String getUuid() {
		return UUID.randomUUID().toString();
	}

	private void getBankDetails(Map<String, JobParameter<?>> jobParameters, EDPBankDetailsResponseDto responseDto) {
		log.info("Inside EDPBankLookupTasklet >> getBankDetails >> START");

		List<BankDetails> bankDetailsList = new ArrayList<>();
		String bankSelectQuery = jobParameters.get(SWIFT_CODE_QUERY).getValue().toString();

		String formattedDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

		String participatingBanksBic = responseDto.getParticipants().stream().map(p -> "'" + p.getBic() + "'")
				.collect(Collectors.joining(", "));

		log.info("Participating Banks BIC > [{}]", participatingBanksBic);

		List<String> bicList = responseDto.getParticipants().stream()
				.map(EDPBankDetailsResponseDto.Participants::getBic).toList();

		String updateInactiveQuery = jobParameters.get(DEACTIVE_SWIFT_CODE).toString();
		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("bicList", bicList);

		try {
			rdsNamedParameterJdbcTemplate.update(updateInactiveQuery, paramMap);
		} catch (Exception e) {
			log.error("Failed to inactivate the deleted banks in EDP-CM mapping", e);
			throw new ApplicationException("Failed to EDPBankLookupTasklet >> inactivateBank");
		}

		for (EDPBankDetailsResponseDto.Participants participant : responseDto.getParticipants()) {
			log.info("Processing BIC CODE: {}", participant.getBic());

			Map<String, Object> params = new HashMap<>();
			params.put("bicCode", participant.getBic());

			try {
				List<BankDetails> bankDetails = rdsNamedParameterJdbcTemplate.query(bankSelectQuery, params,
						new BankLookupMapper());
				bankDetailsList.addAll(bankDetails);
			} catch (Exception e) {
				log.error("Failed to get EDPBankLookupTasklet >> getBankDetails", e);
				throw new ApplicationException("Failed to EDPBankLookupTasklet >> getBankDetails");
			}

			log.info("Bank details count: {}", bankDetailsList.size());

			if (bankDetailsList.isEmpty()) {
				insertNewRecord(participant, jobParameters, formattedDateTime);
			} else {
				updateName(bankDetailsList, participant, jobParameters, formattedDateTime);
			}
		}
		log.info("Inside EDPBankLookupTasklet >> getBankDetails >> END");
	}

	private EDPBankDetailsRequestDto mapEdpDetailsRequestDto(Map<String, String> configMap, String svcReqId,
			String rqId) {
		EDPBankDetailsRequestDto dto = new EDPBankDetailsRequestDto();
		dto.setChannelId("CEW");
		dto.setSvcReqId(svcReqId);
		dto.setSvcCode(configMap.getOrDefault("SUB_SVC_CODE", "DEFAULT_CODE"));
		dto.setRqId(rqId);
		dto.setTxRef(String.valueOf(System.currentTimeMillis()));
		dto.setRqTime(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
		return dto;
	}

	private void updateName(List<BankDetails> bankDetailsList, EDPBankDetailsResponseDto.Participants participant,
			Map<String, Object> jobParameters, String formattedDateTime) {
		for (BankDetails bank : bankDetailsList) {
			if (!bank.getBankName().equalsIgnoreCase(participant.getName())) {
				String bankUpdateQuery = jobParameters.get(NAME_UPDATE_QUERY).toString();
				Map<String, Object> params = new HashMap<>();
				params.put("BANK_NAME", participant.getName());
				params.put("updatedTime", formattedDateTime);
				params.put("bic", participant.getBic());

				try {
					rdsNamedParameterJdbcTemplate.update(bankUpdateQuery, params);
				} catch (Exception e) {
					log.error("Failed to update bank name", e);
					throw new ApplicationException("Failed to update bank name");
				}
			}
		}
	}

	private void insertNewRecord(EDPBankDetailsResponseDto.Participants participant, Map<String, Object> jobParameters, String formattedDateTime) {

	private void insertNewRecord(EDPBankDetailsResponseDto.Participants participants, Map<String, Object> jobParameters,
			String formattedDateTime) {
		List<String> resourceIds = Arrays.asList("RESOURCE_1", "RESOURCE_2", "RESOURCE_3"); // Replace with actual
																							// resources

		for (String resource : resourceIds) {
			insertRecord(jobParameters, resource, participants, formattedDateTime);
		}
	}

	private void insertMissingRecord(List<BankDetails> bankDetailsList,
			EDPBankDetailsResponseDto.Participants participants, Map<String, Object> jobParameters,
			String formattedDateTime) {
		bankDetailsList.sort(Comparator.comparing(BankDetails::getResourceId));

		List<String> existingResources = bankDetailsList.stream().map(BankDetails::getResourceId).toList();

		List<String> resourceIds = Arrays.asList("RESOURCE_1", "RESOURCE_2", "RESOURCE_3"); // Replace with actual
																							// resources

		List<String> missingResources = resourceIds.stream().filter(resource -> !existingResources.contains(resource))
				.toList();

		for (String resource : missingResources) {
			insertRecord(jobParameters, resource, participants, formattedDateTime);
		}
	}

	private void insertRecord(Map<String, Object> jobParameters, String resource,
			EDPBankDetailsResponseDto.Participants participants, String formattedDateTime) {
		String countryCode = jobParameters.get("RDS_BANK_COUNTRY_CODE").toString();
		String countryName = jobParameters.get("RDS_BANK_COUNTRY_NAME").toString();
		String bankInsertQuery = jobParameters.get(INSERT_SWIFT_CODE).toString();

		Map<String, Object> params = new HashMap<>();
		params.put("resourceId", resource);
		params.put("bankEntityId", "UOBS"); // Replace with actual constant
		params.put("bankName", participants.getName());
		params.put("swiftCode", participants.getBic());
		params.put("updatedDate", formattedDateTime);
		params.put("countryCode", countryCode);
		params.put("countryName", countryName);
		params.put("status", "ACTIVE");
		params.put("createdDate", formattedDateTime);
		params.put("institutionStatus", "INSTITUTION_STATUS"); // Replace with actual constant

		try {
			rdsNamedParameterJdbcTemplate.update(bankInsertQuery, params);
			log.info("Inserted record for resource: {}, BIC: {}", resource, participants.getBic());
		} catch (Exception e) {
			log.error("Failed to insert record for resource {} and BIC {}", resource, participants.getBic(), e);
			throw new ApplicationException("Failed to insert record");
		}
	}

}
