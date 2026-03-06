<template>
	<el-dialog :title="title" v-model="dialogVisible" width="600px" :before-close="handleClose">
		<el-form :model="form" label-width="120px">
			<el-form-item label="通知编号">
				<el-input v-model="form.tongzhibianhao" readonly></el-input>
			</el-form-item>
			<el-form-item label="医生账号">
				<el-input v-model="form.yishengzhanghao" readonly></el-input>
			</el-form-item>
			<el-form-item label="用户账号">
				<el-input v-model="form.zhanghao" readonly></el-input>
			</el-form-item>
			<el-form-item label="通知类型">
				<el-tag v-if="form.tongzhileixing == 1" type="success">预约成功通知</el-tag>
				<el-tag v-else-if="form.tongzhileixing == 2" type="warning">就诊前提醒</el-tag>
				<el-tag v-else-if="form.tongzhileixing == 3" type="primary">就诊当天提醒</el-tag>
			</el-form-item>
			<el-form-item label="通知内容">
				<el-input type="textarea" v-model="form.tongzhineirong" readonly :rows="3"></el-input>
			</el-form-item>
			<el-form-item label="发送状态">
				<el-tag v-if="form.fasongzhuangtai == 0" type="info">待发送</el-tag>
				<el-tag v-else-if="form.fasongzhuangtai == 1" type="success">发送成功</el-tag>
				<el-tag v-else-if="form.fasongzhuangtai == 2" type="danger">发送失败</el-tag>
			</el-form-item>
			<el-form-item label="重试次数">
				<el-input v-model="form.chongshicishu" readonly></el-input>
			</el-form-item>
			<el-form-item label="失败原因" v-if="form.shibaiyuanyin">
				<el-input type="textarea" v-model="form.shibaiyuanyin" readonly :rows="2"></el-input>
			</el-form-item>
			<el-form-item label="计划发送时间">
				<el-input v-model="form.jihuafasongshijian" readonly></el-input>
			</el-form-item>
			<el-form-item label="实际发送时间" v-if="form.shijifasongshijian">
				<el-input v-model="form.shijifasongshijian" readonly></el-input>
			</el-form-item>
			<el-form-item label="就诊时间">
				<el-input v-model="form.jiuzhenshijian" readonly></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<span class="dialog-footer">
				<el-button @click="handleClose">关闭</el-button>
				<el-button type="warning" v-if="form.fasongzhuangtai == 2" @click="retryClick">重试发送</el-button>
			</span>
		</template>
	</el-dialog>
</template>

<script setup>
import { ref, getCurrentInstance } from 'vue'

const context = getCurrentInstance()?.appContext.config.globalProperties;
const dialogVisible = ref(false)
const title = ref('通知记录详情')
const form = ref({})
const emit = defineEmits(['formModelChange'])

const init = (id, type) => {
	dialogVisible.value = true
	getInfo(id)
}

const getInfo = (id) => {
	context.$http({
		url: `tongzhijilu/info/${id}`,
		method: 'get'
	}).then(res => {
		form.value = res.data.data
	})
}

const handleClose = () => {
	dialogVisible.value = false
	form.value = {}
}

const retryClick = () => {
	context.$http({
		url: `tongzhijilu/retry/${form.value.id}`,
		method: 'post'
	}).then(res => {
		if(res.data.code == 0) {
			context?.$toolUtil.message('重试发送成功', 'success')
			getInfo(form.value.id)
			emit('formModelChange')
		} else {
			context?.$toolUtil.message(res.data.msg || '重试发送失败', 'error')
		}
	})
}

defineExpose({
	init
})
</script>

<style scoped>
.dialog-footer {
	display: flex;
	justify-content: flex-end;
	gap: 10px;
}
</style>
