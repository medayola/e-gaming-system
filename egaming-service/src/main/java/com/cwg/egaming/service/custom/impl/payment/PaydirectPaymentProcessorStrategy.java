package com.cwg.egaming.service.custom.impl.payment;

import com.cwg.egaming.domain.PaymentMethod;
import com.cwg.egaming.domain.util.AppConstant;
import com.cwg.egaming.service.custom.UtilOperationService;
import com.cwg.egaming.service.custom.payment.PaymentProcessorStrategy;
import com.cwg.egaming.service.custom.util.MessageDigestGenerator;
import com.cwg.egaming.service.dto.ResponseStatusDto;
import com.cwg.egaming.service.dto.model.AbstractPayloadDto;
import com.cwg.egaming.service.dto.paydirect.PayDirectDto;
import com.cwg.egaming.service.dto.paydirect.PayDirectResponseDto;
import com.cwg.egaming.service.exception.ModelNotFoundException;
import com.cwg.egaming.service.gen.PaymentMethodService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.inject.Inject;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

/**
 * @author .: Owolabi Babalola Joseph
 * @email ..: babs.owolabi@gmail.com, owolabi.babalola@cwg-plc.com
 * @created : 10/26/17 9:17 AM
 */
@Service("PayDirectService")
public class PaydirectPaymentProcessorStrategy implements PaymentProcessorStrategy {

    private static final Logger LOGGER= LoggerFactory.getLogger(PaydirectPaymentProcessorStrategy.class);

//    private static final String PAYDIRECT_URL= "http://41.78.157.184:9000/api/vi/pd/create-pay";

    @Inject
    PaymentMethodService paymentMethodService;

    @Inject
    UtilOperationService utilOperationService;

    @Override
    public Map<String, Object> buildPayLoad(AbstractPayloadDto abstractPayloadDto) {
        return null;
    }

    @Override
    public ResponseStatusDto getTransactionStatus(Map<String, String> parameterMap) {
        return null;
    }


    /**
     * integration paydirect service
     * @param abstractPayloadDto
     * @return
     */
    @Override
    public ResponseStatusDto getTransactionStatus(AbstractPayloadDto abstractPayloadDto) throws ModelNotFoundException {



        LOGGER.debug(" about consumning paydirect service {} ", abstractPayloadDto.getClientId());

        Optional<PaymentMethod> foundPaymentMethod= paymentMethodService.getRepository()
                .findByClientId(abstractPayloadDto.getClientId());

        if(!foundPaymentMethod.isPresent())
            throw new ModelNotFoundException(" client not found {}  ", abstractPayloadDto.getClientId());
        try{
            Date date= new Date();


            SimpleDateFormat sdfr = new SimpleDateFormat("dd/MM/yyyy");

            String transactionId=abstractPayloadDto.getTransactionId();


            //step 1: compute hash
            String message = new StringBuilder(abstractPayloadDto.getClientId())
                    .append(transactionId)
                    .append(abstractPayloadDto.getPayerEmail()) // Product Description
                    .append(abstractPayloadDto.getClientSecret())
                    .append(utilOperationService.convertToKobo
                            (abstractPayloadDto.getAmount().doubleValue()))
                    .append(abstractPayloadDto.getPayerAddress()).toString();

            String hash= MessageDigestGenerator.computeHash(message);

            LOGGER.info(" message {}, \nhash generated {} ", message, hash);
            PayDirectDto payDirectDto= PayDirectDto.builder()
                    .hash(hash)
                    .description(abstractPayloadDto.getPayerDescription())
                    .amount(BigDecimal.valueOf(utilOperationService.convertToKobo
                            (abstractPayloadDto.getAmount().doubleValue())))
                    .channelName(abstractPayloadDto.getChannelName())
                    .clientId(abstractPayloadDto.getClientId())
                    .dateBooked(AppConstant.dateFormat.format(ZonedDateTime.now()))
                    .dateExpired(AppConstant.dateFormat.format(ZonedDateTime.now().plusDays(3)))
                    .firstName(abstractPayloadDto.getPayerName())
                    .lastName(abstractPayloadDto.getPayerName())
                    .email(abstractPayloadDto.getPayerEmail())
                    .itemCode(abstractPayloadDto.getItemCode())
                    .location(abstractPayloadDto.getPayerAddress())
                    .paymentDate(AppConstant.dateFormat.format(ZonedDateTime.now()))
                    .paymentMethodName("CASH")
                    .serviceNumber(transactionId)
                    .build();

            RestTemplate template= new RestTemplate();

            PayDirectResponseDto responseStatusDto= template.postForObject(abstractPayloadDto.getCallbackURL(),
                    payDirectDto, PayDirectResponseDto.class);

            LOGGER.info(" response status {} ", responseStatusDto);

            ResponseStatusDto responseStatusDto1= ResponseStatusDto.builder()
                    .payDirectResponseDto(responseStatusDto)
                    .build();
            LOGGER.info(" response status {} ", responseStatusDto);

            return responseStatusDto1;
        }catch(Exception e){
            e.printStackTrace();
        }
        return null;
    }
}
