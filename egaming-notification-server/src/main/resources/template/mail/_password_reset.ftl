<#include "../layout/header.ftl">

<tr>
    <td class="container-padding content" align="left">
        <br>

        <div class="title">Reset Password</div>
        <br>

        <div class="body-text">

            <br/>
            <span>Dear ${headers.requesterFirstName},</span>
            <br/>
            <br/>
            We have received your request to change the password on your ESGC account.
            <br/>
            <br/>
            <b>Password Reset Code : </b>  ${headers.passwordResetCode}
            <br/>
            <br/>
            In order to proceed with your request, simply use the <b>Password Reset Code</b>
            in the change password page after clicking the button below.
            <br/>
            <br/>

            <a class="btn btn-primary"
               href="${headers.mainAppUrl}/password-reset-complete.srf?xf=${headers.requesterEncUserId}"
               target="_top">
                Reset Password
            </a>
            <br/>
            <br/>

            <p/>
            <p/>

            Regards,
            Enugu State Gaming Commission.

        <#include "../layout/signature.ftl">

        </div>


    </td>
</tr>

<#include "../layout/footer.ftl">