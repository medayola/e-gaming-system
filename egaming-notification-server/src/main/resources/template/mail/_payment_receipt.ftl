<#include "../layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">Payment Notification</div>
        <br>

        <div class="body-text">

            <br/>
            <span>Dear ${headers.firstName!"Valued Customer"},</span>
            <br/>
            <br/>
            You have just made a payment to ${headers.billerName}.
            Please find the receipt of your payment in the attachment.
            <br/>

            <p/>
            <p/>

            Thanks for choosing Billsnpay.

        <#include "../layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "../layout/footer.ftl">