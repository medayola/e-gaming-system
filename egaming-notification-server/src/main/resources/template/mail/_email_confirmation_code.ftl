<#include "../layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">Email Verification</div>

        <div class="body-text">

            <br/>
            <span>Dear ${headers.firstName},</span>
            <br/>
            <br/>

            Please use the <strong>Confirmation code</strong> below to complete your transaction.

            <br/>
            <br/>

            <span style="width: 100%; text-align: center; font-size: 1.7em; font-weight: bolder; display: block">
                <span style="font-weight: bolder">${headers.token}</span>
            </span>

            <br/>
            <br/>

            Thank you for using the Enugu State Gaming Commission System (ESGC).

            <p>
            <p/>

        <#include "../layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "../layout/footer.ftl">